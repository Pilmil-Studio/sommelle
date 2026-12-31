package fr.sommelle.shared

import fr.sommelle.core.presentation.CognitiveDistortion
import fr.sommelle.core.presentation.CognitiveModule
import fr.sommelle.core.presentation.ScreeningQuestion
import fr.sommelle.core.protocol.SleepFactorType
import fr.sommelle.shared.ui.SharedStrings
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SharedStringsTest {

    @Test
    fun `toutes les six langues evitent gamification emoji et horloge nocturne`() {
        val forbidden = Regex(
            pattern = """\b(badge|unlock|débloqu|freischalt|odblok|розблок|desbloque|streak|trophy|reward|leaderboard)\b""",
            option = RegexOption.IGNORE_CASE,
        )
        val clock = Regex("""\b([01]?\d|2[0-3]):[0-5]\d\b|countdown|décompte""", RegexOption.IGNORE_CASE)
        val rawEnum = Regex("""\b(SHIFT_WORK|WAKE_VARIABILITY|CATASTROPHIZING|PARADOXICAL_INTENTION|PRE_SLEEP_AWAKE_IN_BED|MORNING_LINGER_IN_BED)\b""")

        assertTrue(SharedStrings.allLanguages.size == 6)
        SharedStrings.allLanguages.forEach { s ->
            val reportLabels = SleepReportLabels.forLanguage(s.languageCode)
            val all = listOf(
                s.welcomeTitle, s.welcomeBody, s.resultBody, s.phaseObservation, s.phaseWeek(1),
                s.phaseMaintenance, s.proposalManual, s.exportNonDiagnostic, s.exportCsvWarningBody,
                s.settingsBackupPolicy, s.settingsFeedbackHint, s.settingsNotMedicalDevice,
                s.medicalTitle, s.medicalHint, s.medicalNone, s.diaryQuality, s.unsure,
            ) + s.screeningQuestions.values + s.moduleTitles.values + s.moduleSummaries.values + s.distortionLabels.values
            all.forEach { text ->
                assertTrue(text.isNotBlank(), "Chaîne vide dans ${s.languageCode}")
                assertFalse(forbidden.containsMatchIn(text), "Terme interdit dans ${s.languageCode}: $text")
                assertFalse(rawEnum.containsMatchIn(text), "Nom d'enum brut dans ${s.languageCode}: $text")
            }
            ScreeningQuestion.entries.forEach { q ->
                assertTrue(s.screeningQuestion(q).isNotBlank(), "Question manquante $q en ${s.languageCode}")
            }
            CognitiveModule.entries.forEach { m ->
                assertTrue(s.moduleTitle(m).isNotBlank(), "Titre module manquant $m en ${s.languageCode}")
                assertTrue(s.moduleSummary(m).isNotBlank(), "Résumé module manquant $m en ${s.languageCode}")
            }
            CognitiveDistortion.entries.forEach { d ->
                assertTrue(s.distortionLabel(d).isNotBlank(), "Biais manquant $d en ${s.languageCode}")
            }
            SleepFactorType.entries.forEach { f ->
                val line = reportLabels.factorLine(f, 3, 5)
                assertTrue(line.contains("3/5"), "Ratio k/n manquant pour $f en ${s.languageCode}: $line")
                assertFalse(rawEnum.containsMatchIn(line), "Nom d'enum brut dans factorLine $f en ${s.languageCode}: $line")
            }
            val nightTexts = listOf(s.nightTitle, s.nightStimulusHint, s.nightInhale, s.nightExhale, s.nightBreathHint, s.nightShuffleHint) + s.nightPmrSteps
            nightTexts.forEach { text ->
                assertFalse(clock.containsMatchIn(text), "Horloge/décompte dans ${s.languageCode}: $text")
            }
            assertTrue(s.welcomeBody.contains("7"), "La durée totale de 7 semaines doit être explicite en ${s.languageCode}")
            assertTrue(reportLabels.nonDiagnosticBanner.isNotBlank())
        }
    }
}
