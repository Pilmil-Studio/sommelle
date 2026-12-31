package fr.sommelle.core.protocol

import fr.sommelle.core.model.DiaryEntry
import fr.sommelle.core.model.SleepQuality
import fr.sommelle.core.model.SleepWindow
import fr.sommelle.core.model.minusDays
import fr.sommelle.core.model.of
import fr.sommelle.core.model.ofMinutes
import fr.sommelle.core.model.plusDays
import fr.sommelle.core.model.plusMinutes
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime

class SleepInsightsAnalyzerTest {

    private fun entry(
        dayOffset: Long,
        wakeHour: Int = 7,
        wakeMinute: Int = 0,
        solMinutes: Long = 15,
        wasoMinutes: Long = 0,
        lingerMorningMinutes: Long = 10,
        bedHour: Int = 23,
        preSleepAwakeMinutes: Long = 10,
    ): DiaryEntry {
        val morning = LocalDate.of(2026, 5, 1).plusDays(dayOffset)
        val bed = LocalDateTime.of(morning.minusDays(1), LocalTime.of(bedHour, 0))
        val lightsOut = bed.plusMinutes(preSleepAwakeMinutes)
        val wake = LocalDateTime.of(morning, LocalTime.of(wakeHour, wakeMinute))
        val outOfBed = wake.plusMinutes(lingerMorningMinutes)
        return DiaryEntry(
            nightOf = morning,
            bedTime = bed,
            lightsOutTime = lightsOut,
            sleepOnsetLatency = Duration.ofMinutes(solMinutes),
            awakeningCount = if (wasoMinutes > 0) 2 else 0,
            wakeAfterSleepOnset = Duration.ofMinutes(wasoMinutes),
            finalWakeTime = wake,
            outOfBedTime = outOfBed,
            quality = SleepQuality.GOOD,
        )
    }

    @Test
    fun `moins de 14 nuits ne produit pas de facteurs artificiels`() {
        val entries = (0L until 10L).map { entry(it) }
        val report = SleepInsightsAnalyzer().analyze(entries)

        assertFalse(report.hasEnoughDataForFactors)
        assertTrue(report.factors.isEmpty())
        assertEquals(7, report.motivatingNights.size)
        assertNotNull(report.smoothedEfficiency)
    }

    @Test
    fun `detecte la variabilite du lever associee aux endormissements longs sur 14 jours`() {
        val entries = (0L until 14L).map { day ->
            if (day % 4L == 0L) {
                entry(day, wakeHour = 9, wakeMinute = 30, solMinutes = 50)
            } else {
                entry(day, wakeHour = 7, wakeMinute = 0, solMinutes = 12)
            }
        }
        val report = SleepInsightsAnalyzer().analyze(entries)

        assertTrue(report.hasEnoughDataForFactors)
        val wakeFactor = report.factors.firstOrNull { it.type == SleepFactorType.WAKE_VARIABILITY }
        assertTrue(wakeFactor != null, "WAKE_VARIABILITY attendu dans ${report.factors}")
        assertTrue(wakeFactor.exposedDifficultRate > wakeFactor.baselineDifficultRate)
        assertEquals(wakeFactor.exposedNights, wakeFactor.affectedNights)
    }

    @Test
    fun `jeu synthetique 30 jours detecte eveils nocturnes et temps eveille avant sommeil`() {
        val entries = (0L until 30L).map { day ->
            if (day % 3L == 0L) {
                entry(day, solMinutes = 45, wasoMinutes = 35, preSleepAwakeMinutes = 45)
            } else {
                entry(day, solMinutes = 12, wasoMinutes = 0, preSleepAwakeMinutes = 5)
            }
        }
        val report = SleepInsightsAnalyzer().analyze(entries)

        assertEquals(30, report.analyzedNights)
        assertTrue(report.hasEnoughDataForFactors)
        assertTrue(report.factors.any { it.type == SleepFactorType.PRE_SLEEP_AWAKE_IN_BED })
        assertTrue(report.factors.size in 1..3)
    }

    @Test
    fun `jeu synthetique 90 jours suit amelioration progressive sous restriction`() {
        val entries = (0L until 90L).map { day ->
            when {
                day < 30L -> entry(day, solMinutes = 60, wasoMinutes = 45, lingerMorningMinutes = 40)
                day < 60L -> entry(day, solMinutes = 30, wasoMinutes = 20, lingerMorningMinutes = 15)
                day < 83L -> entry(day, solMinutes = 25, wasoMinutes = 15, lingerMorningMinutes = 10)
                else -> entry(day, solMinutes = 10, wasoMinutes = 0, lingerMorningMinutes = 5)
            }
        }
        val current = SleepWindow(
            bedTime = LocalTime.of(23, 30),
            wakeTime = LocalTime.of(7, 0),
            duration = Duration.ofMinutes(450),
            effectiveFrom = LocalDate.of(2026, 7, 20),
            protocolVersion = ProtocolConfig.DEFAULT.version,
        )
        val profile = RestrictionProfile(
            minimumWindow = ProtocolConfig.DEFAULT.defaultMinimumWindow,
            increaseThreshold = ProtocolConfig.DEFAULT.increaseThreshold,
            decreaseThreshold = ProtocolConfig.DEFAULT.decreaseThreshold,
        )
        val report = SleepInsightsAnalyzer().analyze(
            entries = entries,
            currentWindow = current,
            profile = profile,
            effectiveFrom = LocalDate.of(2026, 7, 30),
        )

        assertEquals(90, report.analyzedNights)
        assertEquals(EfficiencyTrend.IMPROVING, report.efficiencyTrend)
        assertEquals(WindowChange.INCREASED, report.windowDecision?.change)
        assertEquals(7, report.motivatingNights.size)
    }

    @Test
    fun `une seule mauvaise nuit isolee ne fait pas basculer la tendance en baisse`() {
        for (badNight in 7L..13L) {
            val nights = (0L..13L).map { day ->
                if (day == badNight) {
                    entry(day, solMinutes = 120, wasoMinutes = 90, lingerMorningMinutes = 5)
                } else {
                    entry(day, solMinutes = 12, wasoMinutes = 0, lingerMorningMinutes = 5)
                }
            }
            val report = SleepInsightsAnalyzer().analyze(nights)
            assertEquals(EfficiencyTrend.STABLE, report.efficiencyTrend, "Nuit $badNight")
            assertTrue(assertNotNull(report.smoothedEfficiency) > assertNotNull(report.recentEfficiency))
        }
    }
}
