package fr.sommelle.feature.settings

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FeedbackMailtoTest {

    @Test
    fun `construit un lien mailto avec sujet seul sans aucune donnee preemplie`() {
        val uri = FeedbackMailto.buildUri("Sommelle - Retour volontaire")

        assertEquals("mailto:contact@pilmil.org?subject=Sommelle%20-%20Retour%20volontaire", uri)
        assertFalse(uri.contains("body=", ignoreCase = true))
        assertFalse(uri.contains("cc=", ignoreCase = true))
        assertFalse(uri.contains("bcc=", ignoreCase = true))
        assertFalse(uri.contains("attachment=", ignoreCase = true))
    }

    @Test
    fun `utilise le sujet par defaut si vide`() {
        val uri = FeedbackMailto.buildUri("   ")

        assertTrue(uri.startsWith("mailto:contact@pilmil.org?subject=Sommelle"))
        assertFalse(uri.contains("body=", ignoreCase = true))
    }
}
