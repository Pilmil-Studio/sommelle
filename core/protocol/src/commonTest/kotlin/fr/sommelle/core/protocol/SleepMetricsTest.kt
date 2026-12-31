package fr.sommelle.core.protocol

import fr.sommelle.core.model.*

import kotlin.time.Duration
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class SleepMetricsTest {

    @Test
    fun `calcul des indicateurs d une nuit`() {
        // Coucher 23:00, extinction 23:15, latence 20 min, éveils 30 min, réveil 06:30, lever 06:45.
        val m = NightMetrics.of(entry())
        assertEquals(Duration.ofMinutes(465), m.timeInBed)
        assertEquals(Duration.ofMinutes(385), m.totalSleepTime)
        assertEquals(385.0 / 465.0, m.sleepEfficiency, 1e-9)
    }

    @Test
    fun `le temps passe au lit avant l extinction compte dans le temps au lit mais pas dans le sommeil`() {
        val reading = NightMetrics.of(entry(bed = "22:15", lightsOut = "23:15"))
        assertEquals(Duration.ofMinutes(510), reading.timeInBed)
        assertEquals(Duration.ofMinutes(385), reading.totalSleepTime)
    }

    @Test
    fun `une entree invalide est refusee`() {
        assertFailsWith<IllegalArgumentException> { NightMetrics.of(entry(outOfBed = "06:00")) }
    }

    @Test
    fun `synthese d une periode ponderee par la duree des nuits`() {
        val nights = listOf(
            night(MONDAY, timeInBedMin = 480, totalSleepMin = 360),
            night(MONDAY.minusDays(1), timeInBedMin = 360, totalSleepMin = 330),
        )
        val s = PeriodSummary.of(nights)!!
        assertEquals(2, s.loggedNights)
        assertEquals(Duration.ofMinutes(420), s.meanTimeInBed)
        assertEquals(Duration.ofMinutes(345), s.meanTotalSleepTime)
        assertEquals(690.0 / 840.0, s.sleepEfficiency, 1e-9)
    }

    @Test
    fun `une nuit saisie deux fois n est comptee qu une fois`() {
        val dup = listOf(night(MONDAY, 480, 360), night(MONDAY, 480, 360))
        assertEquals(1, PeriodSummary.of(dup)!!.loggedNights)
    }

    @Test
    fun `periode vide`() {
        assertNull(PeriodSummary.of(emptyList()))
    }

    @Test
    fun `une nuit traversant minuit se mesure sur les heures saisies`() {
        // Coucher et extinction 23:30, latence 20 min, éveils 10 min, réveil 07:15, lever 07:30.
        val m = NightMetrics.of(
            entry(bed = "23:30", lightsOut = "23:30", latencyMin = 20, awakenings = 1, wasoMin = 10, finalWake = "07:15", outOfBed = "07:30"),
        )
        assertEquals(Duration.ofMinutes(480), m.timeInBed)
        assertEquals(Duration.ofMinutes(435), m.totalSleepTime)
        assertEquals(435.0 / 480.0, m.sleepEfficiency, 1e-9)
    }

    @Test
    fun `un soir de changement d heure la duree reste celle des heures saisies`() {
        // Contrat actuel : durées civiles, sans fuseau enregistré. À Paris, la même saisie 23:30 → 07:30
        // représente 420 min écoulées le 29 mars 2026 et 540 min le 25 octobre 2026. Toute évolution est
        // une décision à valider, à consigner dans docs/protocole.html (qui ne traite pas encore le sujet).
        // Ce test ne fixe pas de fuseau : il ne détecte un passage à l'heure locale que sur une machine
        // dont le fuseau change d'heure à ces dates (pas sur un runner en UTC).
        listOf(LocalDate.of(2026, 3, 29), LocalDate.of(2026, 10, 25)).forEach { nightOf ->
            val m = NightMetrics.of(
                entry(nightOf = nightOf, bed = "23:30", lightsOut = "23:30", latencyMin = 20, awakenings = 1, wasoMin = 10, finalWake = "07:30", outOfBed = "07:30"),
            )
            assertEquals(Duration.ofMinutes(480), m.timeInBed)
            assertEquals(Duration.ofMinutes(450), m.totalSleepTime)
        }
    }
}
