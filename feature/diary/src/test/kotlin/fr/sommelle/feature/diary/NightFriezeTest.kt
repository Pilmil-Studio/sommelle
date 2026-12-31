package fr.sommelle.feature.diary

import fr.sommelle.core.model.of
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class NightFriezeTest {

    @Test
    fun `conversion aller-retour sur une nuit traversant minuit`() {
        val times = listOf(
            LocalTime.of(18, 0),
            LocalTime.of(23, 30),
            LocalTime.of(0, 0),
            LocalTime.of(0, 30),
            LocalTime.of(7, 30),
            LocalTime.of(11, 45),
        )
        for (time in times) {
            val offset = NightFriezeScale.timeToOffset(time)
            assertEquals(time, NightFriezeScale.offsetToTime(offset))
        }
        assertTrue(NightFriezeScale.timeToOffset(LocalTime.of(0, 30)) > NightFriezeScale.timeToOffset(LocalTime.of(23, 30)))
    }

    @Test
    fun `arrondi au quart d heure et borne avant midi`() {
        assertEquals(LocalTime.of(23, 30), NightFriezeScale.offsetToTime(335))
        assertEquals(LocalTime.of(23, 45), NightFriezeScale.offsetToTime(340))
        assertEquals(LocalTime.of(11, 45), NightFriezeScale.offsetToTime(NightFriezeScale.MAX_OFFSET + 60))
        assertEquals(0, NightFriezeScale.timeToOffset(LocalTime.of(16, 0)))
    }

    @Test
    fun `les poignees restent ordonnees avec au moins quinze minutes d ecart`() {
        val bed2330 = NightFriezeScale.timeToOffset(LocalTime.of(23, 30))
        val wake0730 = NightFriezeScale.timeToOffset(LocalTime.of(7, 30))

        assertEquals(wake0730 - 15, NightFriezeScale.clampBedOffset(wake0730 + 30, wake0730))
        assertEquals(bed2330 + 15, NightFriezeScale.clampWakeOffset(bed2330 - 30, bed2330))
    }
}
