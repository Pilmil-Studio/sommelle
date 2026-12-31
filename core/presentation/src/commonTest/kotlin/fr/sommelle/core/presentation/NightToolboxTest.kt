package fr.sommelle.core.presentation

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class NightToolboxTest {

    @Test
    fun `respiration 4s inspire 6s expire reste bornee`() {
        val start = BreathingPacer.at(0L)
        assertEquals(BreathPhase.INHALE, start.phase)
        assertEquals(0.35f, start.radiusFraction, 0.01f)

        val peak = BreathingPacer.at(4_000L)
        assertEquals(BreathPhase.EXHALE, peak.phase)
        assertEquals(1.0f, peak.radiusFraction, 0.01f)

        val midExhale = BreathingPacer.at(7_000L)
        assertEquals(BreathPhase.EXHALE, midExhale.phase)
        assertTrue(midExhale.radiusFraction in 0.35f..1.0f)

        val wrapped = BreathingPacer.at(BreathingPacer.CYCLE_MS)
        assertEquals(BreathPhase.INHALE, wrapped.phase)
        assertEquals(0.35f, wrapped.radiusFraction, 0.01f)
    }

    @Test
    fun `brouillage cognitif couvre les six langues sans mot vide`() {
        listOf("fr", "en", "es", "de", "pl", "uk").forEach { lang ->
            val words = CognitiveShuffleDeck.words(lang)
            assertTrue(words.size >= 8, "Trop peu de mots pour $lang")
            assertTrue(words.all { it.isNotBlank() })
            val firstWord = CognitiveShuffleDeck.wordAt(0, lang)
            assertEquals(firstWord[0], CognitiveShuffleDeck.letterAt(0, 0, lang))
            assertEquals(firstWord[0], CognitiveShuffleDeck.letterAt(0, firstWord.length, lang))
        }
    }
}
