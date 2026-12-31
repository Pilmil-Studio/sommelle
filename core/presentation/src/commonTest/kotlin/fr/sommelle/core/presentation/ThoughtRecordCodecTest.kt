package fr.sommelle.core.presentation

import fr.sommelle.core.model.of
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ThoughtRecordCodecTest {

    @Test
    fun `aller retour json preserve les echappements sauts de ligne et null`() {
        val original = listOf(
            ThoughtRecord(
                id = "t-1",
                createdOn = LocalDate.of(2026, 12, 29),
                automaticThought = "Si je dors mal \"ce soir\",\ndemain sera fichu\\totalement.",
                distortion = CognitiveDistortion.CATASTROPHIZING,
                facts = "J'ai déjà géré mes réunions après 5\th de sommeil.",
                balancedThought = "La journée peut être fatigante, rarement impossible.",
            ),
            ThoughtRecord(
                id = "t-2",
                createdOn = LocalDate.of(2026, 12, 28),
                automaticThought = "Je n'ai aucun contrôle.",
                distortion = null,
                facts = "Je garde un lever régulier.",
                balancedThought = "Je peux agir sur le cadre du sommeil.",
            ),
        )

        val encoded = ThoughtRecordCodec.encode(original)
        val decoded = ThoughtRecordCodec.decode(encoded)

        assertEquals(original, decoded)
        assertNull(decoded[1].distortion)
    }

    @Test
    fun `ignore une entree invalide sans planter`() {
        assertTrue(ThoughtRecordCodec.decode(null).isEmpty())
        assertTrue(ThoughtRecordCodec.decode("corrompu {{{").isEmpty())
        assertTrue(ThoughtRecordCodec.decode("""[{"id":"","createdOn":"bad"}]""").isEmpty())
    }

    @Test
    fun `borne le nombre de fiches a MAX_RECORDS`() {
        val records = (1..70).map { i ->
            ThoughtRecord(
                id = "id-$i",
                createdOn = LocalDate.of(2026, 12, 29),
                automaticThought = "Pensée $i",
                distortion = CognitiveDistortion.ALL_OR_NOTHING,
                facts = "Fait $i",
                balancedThought = "Nuance $i",
            )
        }
        val decoded = ThoughtRecordCodec.decode(ThoughtRecordCodec.encode(records))
        assertEquals(ThoughtRecordCodec.MAX_RECORDS, decoded.size)
        assertEquals("id-1", decoded.first().id)
    }
}
