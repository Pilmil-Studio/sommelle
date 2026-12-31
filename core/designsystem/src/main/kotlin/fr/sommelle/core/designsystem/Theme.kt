package fr.sommelle.core.designsystem

import android.app.Activity
import android.content.Context
import android.os.Build
import android.view.View
import android.view.WindowInsetsController
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.time.LocalTime

/** Palette Pilmil « Carnet de terrain × Objet-Outil » : contrastes vérifiés WCAG 2.2 AA (ContrastTest). */
object SommelleColors {
    // Clair : fond neutre chaud minéral, surface blanche, un seul accent (bleu nuit).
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

    // Sombre / nuit : chaud et sans lumière bleue, un seul accent (ambre doux).
    val DarkBg = Color(0xFF111110)
    val DarkSurface = Color(0xFF1A1917)
    val DarkContainer = Color(0xFF262420)
    val DarkInk = Color(0xFFF2F0EB)
    val DarkInkMuted = Color(0xFFB8B4AA)
    val DarkAccent = Color(0xFFD4A56A)
    val DarkBorder = Color(0xFF8A867C)
    val DarkDivider = Color(0xFF2E2C27)
    val DarkError = Color(0xFFE07A5F)

    // Alias sémantiques rétrocompatibles.
    val Night = LightAccent
    val Ember = DarkBg
    val EmberSurface = DarkSurface
    val EmberContainer = DarkContainer
    val Sand = DarkInk
    val SandMuted = DarkInkMuted
    val EmberOutline = DarkBorder
    val AccentDark = DarkAccent
}

private val DayColors: ColorScheme = lightColorScheme(
    primary = SommelleColors.LightAccent,
    onPrimary = SommelleColors.LightBg,
    primaryContainer = SommelleColors.LightContainer,
    onPrimaryContainer = SommelleColors.LightAccent,
    secondary = SommelleColors.LightAccent,
    onSecondary = SommelleColors.LightBg,
    background = SommelleColors.LightBg,
    onBackground = SommelleColors.LightInk,
    surface = SommelleColors.LightSurface,
    onSurface = SommelleColors.LightInk,
    surfaceVariant = SommelleColors.LightSurfaceVariant,
    onSurfaceVariant = SommelleColors.LightInkMuted,
    outline = SommelleColors.LightBorder,
    outlineVariant = SommelleColors.LightDivider,
    error = SommelleColors.LightError,
    onError = SommelleColors.LightSurface,
)

private val NightColors: ColorScheme = darkColorScheme(
    primary = SommelleColors.DarkAccent,
    onPrimary = SommelleColors.DarkBg,
    primaryContainer = SommelleColors.DarkContainer,
    onPrimaryContainer = SommelleColors.DarkInk,
    secondary = SommelleColors.DarkAccent,
    onSecondary = SommelleColors.DarkBg,
    background = SommelleColors.DarkBg,
    onBackground = SommelleColors.DarkInk,
    surface = SommelleColors.DarkSurface,
    onSurface = SommelleColors.DarkInk,
    surfaceVariant = SommelleColors.DarkContainer,
    onSurfaceVariant = SommelleColors.DarkInkMuted,
    outline = SommelleColors.DarkBorder,
    outlineVariant = SommelleColors.DarkDivider,
    error = SommelleColors.DarkError,
    onError = SommelleColors.DarkBg,
)

/** Atkinson Hyperlegible Next (Braille Institute, licence SIL OFL 1.1, voir FONT-LICENSE.txt). */
val Atkinson = FontFamily(
    Font(R.font.atkinson_regular, FontWeight.Normal),
    Font(R.font.atkinson_semibold, FontWeight.SemiBold),
    Font(R.font.atkinson_bold, FontWeight.Bold),
    Font(R.font.atkinson_extrabold, FontWeight.ExtraBold),
)

private fun serifStyle(size: Int, weight: FontWeight, lineHeight: Int = (size * 1.25).toInt()) = TextStyle(
    fontFamily = FontFamily.Serif,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
)

private fun sansStyle(size: Int, weight: FontWeight, lineHeight: Int = (size * 1.35).toInt()) = TextStyle(
    fontFamily = Atkinson,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
)

private fun monoStyle(size: Int, weight: FontWeight, lineHeight: Int = (size * 1.3).toInt()) = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    fontFeatureSettings = "tnum",
)

/**
 * Hiérarchie Pilmil : Serif pour titres d'écran et sections majeures, Sans (Atkinson) pour corps
 * et boutons, Mono tabulaire pour chiffres, dates, durées et labels de section en MAJUSCULES 11.sp.
 */
private val SommelleTypography = Typography(
    displayLarge = monoStyle(52, FontWeight.Bold, 60),
    displayMedium = monoStyle(40, FontWeight.Bold, 48),
    displaySmall = monoStyle(32, FontWeight.Bold, 40),
    headlineLarge = serifStyle(32, FontWeight.Bold, 40),
    headlineMedium = serifStyle(26, FontWeight.Bold, 34),
    headlineSmall = serifStyle(22, FontWeight.Bold, 29),
    titleLarge = serifStyle(20, FontWeight.Bold, 27),
    titleMedium = sansStyle(18, FontWeight.SemiBold, 25),
    titleSmall = sansStyle(16, FontWeight.SemiBold, 22),
    bodyLarge = sansStyle(17, FontWeight.Normal, 25),
    bodyMedium = sansStyle(16, FontWeight.Normal, 24),
    bodySmall = sansStyle(15, FontWeight.Normal, 21),
    labelLarge = sansStyle(16, FontWeight.SemiBold, 22),
    labelMedium = monoStyle(13, FontWeight.Medium, 18),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.08.em,
        fontFeatureSettings = "tnum",
    ),
)

private val SommelleShapes = Shapes(
    extraSmall = RoundedCornerShape(2.dp),
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(4.dp),
    large = RoundedCornerShape(0.dp),
    extraLarge = RoundedCornerShape(0.dp),
)

enum class NightThemeMode {
    AUTO_HOURS,
    ALWAYS_DAY,
    ALWAYS_NIGHT,
    FOLLOW_SYSTEM,
}

data class NightThemeConfig(
    val mode: NightThemeMode = NightThemeMode.AUTO_HOURS,
    val startHour: Int = 21,
    val endHour: Int = 7,
) {
    fun isNightActive(now: LocalTime, systemDark: Boolean): Boolean = when (mode) {
        NightThemeMode.AUTO_HOURS -> isNightHours(now, startHour, endHour)
        NightThemeMode.ALWAYS_DAY -> false
        NightThemeMode.ALWAYS_NIGHT -> true
        NightThemeMode.FOLLOW_SYSTEM -> systemDark
    }
}

object NightThemeStore {
    private const val PREFS_NAME = "sommelle_theme_prefs"
    private const val KEY_MODE = "night_mode"
    private const val KEY_START_HOUR = "night_start_hour"
    private const val KEY_END_HOUR = "night_end_hour"

    private val _config = MutableStateFlow(NightThemeConfig())
    val config: StateFlow<NightThemeConfig> = _config

    @Volatile
    private var loaded = false

    fun load(context: Context): NightThemeConfig {
        if (!loaded) {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val modeName = prefs.getString(KEY_MODE, NightThemeMode.AUTO_HOURS.name)
            val mode = NightThemeMode.entries.firstOrNull { it.name == modeName } ?: NightThemeMode.AUTO_HOURS
            val start = prefs.getInt(KEY_START_HOUR, 21).coerceIn(0, 23)
            val end = prefs.getInt(KEY_END_HOUR, 7).coerceIn(0, 23)
            _config.value = NightThemeConfig(mode, start, end)
            loaded = true
        }
        return _config.value
    }

    fun update(context: Context, transform: (NightThemeConfig) -> NightThemeConfig) {
        val current = load(context)
        val next = transform(current).let {
            it.copy(
                startHour = ((it.startHour % 24) + 24) % 24,
                endHour = ((it.endHour % 24) + 24) % 24,
            )
        }
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_MODE, next.mode.name)
            .putInt(KEY_START_HOUR, next.startHour)
            .putInt(KEY_END_HOUR, next.endHour)
            .apply()
        loaded = true
        _config.value = next
    }
}

/** Vrai si [time] est dans la plage nocturne [startHour]..[endHour]. */
fun isNightHours(time: LocalTime, startHour: Int = 21, endHour: Int = 7): Boolean {
    val start = LocalTime.of(startHour.coerceIn(0, 23), 0)
    val end = LocalTime.of(endHour.coerceIn(0, 23), 0)
    return if (start <= end) {
        time >= start && time < end
    } else {
        time >= start || time < end
    }
}

@Composable
fun SommelleTheme(
    night: Boolean? = null,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    NightThemeStore.load(context)
    val config by NightThemeStore.config.collectAsState()
    val systemDark = isSystemInDarkTheme()
    val effectiveNight = night ?: config.isNightActive(LocalTime.now(), systemDark)
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or
                    WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
                val value = if (effectiveNight) 0 else mask
                window.insetsController?.setSystemBarsAppearance(value, mask)
            } else {
                @Suppress("DEPRECATION")
                val flags = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR else 0
                @Suppress("DEPRECATION")
                window.decorView.systemUiVisibility = if (effectiveNight) {
                    window.decorView.systemUiVisibility and flags.inv()
                } else {
                    window.decorView.systemUiVisibility or flags
                }
            }
        }
    }
    MaterialTheme(
        colorScheme = if (effectiveNight) NightColors else DayColors,
        typography = SommelleTypography,
        shapes = SommelleShapes,
        content = content,
    )
}
