package fr.sommelle.screenshots

import androidx.compose.runtime.Composable
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import fr.sommelle.core.designsystem.SommelleTheme
import fr.sommelle.core.presentation.DiaryStep
import fr.sommelle.feature.diary.DiaryMode
import org.junit.Rule
import org.junit.Test
import java.util.Locale

/**
 * Captures des écrans pour la documentation. Chaque méthode produit une image nommée d'après elle,
 * copiée par la CI dans docs/captures/<méthode>.png (français) et docs/captures/en/<méthode>.png (anglais).
 */
abstract class LocalizedScreens(private val language: String) {

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.copy(locale = language),
        theme = "android:Theme.Material.Light.NoActionBar",
    )

    init {
        Locale.setDefault(Locale.forLanguageTag(language))
    }

    private fun snap(night: Boolean = false, content: @Composable () -> Unit) =
        paparazzi.snapshot { SommelleTheme(night = night) { content() } }

    @Test fun bienvenue() = snap { Samples.Welcome() }
    @Test fun questionnaire() = snap { Samples.Question() }
    @Test fun resultat() = snap { Samples.Result() }
    @Test fun accueil() = snap { Samples.Home() }
    @Test fun accueil_nuit() = snap(night = true) { Samples.Home() }
    @Test fun accueil_observation() = snap { Samples.HomeObservation() }
    @Test fun heure_de_lever() = snap { Samples.WakeTime() }
    @Test fun agenda_heure() = snap { Samples.Diary(DiaryMode.GUIDED, DiaryStep.BED_TIME) }
    @Test fun agenda_estimation() = snap { Samples.Diary(DiaryMode.GUIDED, DiaryStep.SLEEP_ONSET) }
    @Test fun agenda_reveils() = snap { Samples.Diary(DiaryMode.GUIDED, DiaryStep.AWAKENINGS) }
    @Test fun agenda_resume() = snap { Samples.Diary(DiaryMode.SUMMARY, DiaryStep.BED_TIME) }
    @Test fun bilan() = snap { Samples.Week() }
    @Test fun nuit() = snap(night = true) { Samples.Night() }
    @Test fun nuit_respiration() = snap(night = true) { Samples.NightBreathing() }
    @Test fun nuit_brouillage() = snap(night = true) { Samples.NightShuffle() }
    @Test fun accueil_question() = snap { Samples.HomeWithQuestion() }
    @Test fun bilan_programme() = snap { Samples.WeekWithOutcome() }
    @Test fun reglages() = snap { Samples.Settings() }
    @Test fun resume_medecin() = snap { Samples.Report() }
    @Test fun resume_avertissement_csv() = snap { Samples.Report(showCsvWarning = true) }
    @Test fun exercices() = snap { Samples.Exercises() }
    @Test fun exercice() = snap { Samples.Exercise() }
    @Test fun recadrage() = snap { Samples.ThoughtReframing() }
}

/** Captures de vérification pour les 4 langues additionnelles (es, de, pl, uk). */
abstract class LocalizedKeyScreens(private val language: String) {

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.copy(locale = language),
        theme = "android:Theme.Material.Light.NoActionBar",
    )

    init {
        Locale.setDefault(Locale.forLanguageTag(language))
    }

    private fun snap(night: Boolean = false, content: @Composable () -> Unit) =
        paparazzi.snapshot { SommelleTheme(night = night) { content() } }

    @Test fun accueil() = snap { Samples.Home() }
    @Test fun accueil_sombre() = snap(night = true) { Samples.Home() }
    @Test fun bilan() = snap { Samples.Week() }
    @Test fun nuit() = snap(night = true) { Samples.Night() }
    @Test fun recadrage() = snap { Samples.ThoughtReframing() }
    @Test fun export() = snap { Samples.Report() }
    @Test fun reglages() = snap { Samples.Settings() }
}

class ScreensTest : LocalizedScreens("fr")

class ScreensEnTest : LocalizedScreens("en")

class ScreensEsTest : LocalizedKeyScreens("es")

class ScreensDeTest : LocalizedKeyScreens("de")

class ScreensPlTest : LocalizedKeyScreens("pl")

class ScreensUkTest : LocalizedKeyScreens("uk")
