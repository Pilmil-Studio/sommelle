package fr.sommelle.screenshots

import androidx.compose.runtime.Composable
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import fr.sommelle.core.designsystem.SommelleTheme
import org.junit.Rule
import org.junit.Test
import java.util.Locale

/**
 * Captures d'accessibilité à 200 % de taille de texte (langues longues et cyrillique),
 * en clair et en sombre, pour vérifier l'absence de troncature bloquante.
 */
class AccessibilityLargeFontDeTest {

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.copy(locale = "de", fontScale = 2.0f),
        theme = "android:Theme.Material.Light.NoActionBar",
    )

    init {
        Locale.setDefault(Locale.forLanguageTag("de"))
    }

    private fun snap(night: Boolean = false, content: @Composable () -> Unit) =
        paparazzi.snapshot { SommelleTheme(night = night) { content() } }

    @Test fun accueil_clair() = snap(night = false) { Samples.Home() }
    @Test fun accueil_sombre() = snap(night = true) { Samples.Home() }
    @Test fun bilan_clair() = snap(night = false) { Samples.Week() }
    @Test fun bilan_sombre() = snap(night = true) { Samples.Week() }
    @Test fun nuit() = snap(night = true) { Samples.Night() }
    @Test fun recadrage_clair() = snap(night = false) { Samples.ThoughtReframing() }
    @Test fun export_csv_sombre() = snap(night = true) { Samples.Report(showCsvWarning = true) }
    @Test fun reglages_clair() = snap(night = false) { Samples.Settings() }
}

class AccessibilityLargeFontUkTest {

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.copy(locale = "uk", fontScale = 2.0f),
        theme = "android:Theme.Material.Light.NoActionBar",
    )

    init {
        Locale.setDefault(Locale.forLanguageTag("uk"))
    }

    private fun snap(night: Boolean = false, content: @Composable () -> Unit) =
        paparazzi.snapshot { SommelleTheme(night = night) { content() } }

    @Test fun accueil_sombre() = snap(night = true) { Samples.Home() }
    @Test fun bilan_clair() = snap(night = false) { Samples.Week() }
    @Test fun nuit() = snap(night = true) { Samples.Night() }
}
