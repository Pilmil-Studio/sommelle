package fr.sommelle.core.presentation

import fr.sommelle.core.model.systemLanguageCode

/** Outils d'apaisement et de contrôle du stimulus disponibles en mode nuit (sans horloge ni score). */
enum class NightTool {
    STIMULUS_CONTROL,
    BREATHING,
    PMR,
    COGNITIVE_SHUFFLE,
}

enum class BreathPhase { INHALE, EXHALE }

data class BreathState(val phase: BreathPhase, val radiusFraction: Float)

/**
 * Cadence de respiration lente et apaisante (4 s inspiration / 6 s expiration, cycle de 10 s).
 * Aucun chiffre ni décompte n'est exposé à l'écran de nuit : seule la phase et l'amplitude du cercle.
 */
object BreathingPacer {
    const val INHALE_MS = 4_000L
    const val EXHALE_MS = 6_000L
    const val CYCLE_MS = INHALE_MS + EXHALE_MS

    fun at(elapsedMs: Long): BreathState {
        val t = ((elapsedMs % CYCLE_MS) + CYCLE_MS) % CYCLE_MS
        return if (t < INHALE_MS) {
            val f = t.toFloat() / INHALE_MS.toFloat()
            BreathState(BreathPhase.INHALE, 0.35f + 0.65f * f)
        } else {
            val f = (t - INHALE_MS).toFloat() / EXHALE_MS.toFloat()
            BreathState(BreathPhase.EXHALE, 1.0f - 0.65f * f)
        }
    }
}

/**
 * Banque hors ligne de mots neutres et apaisants pour le brouillage cognitif (Beaudoin, 2014).
 * Chaque mot est parcouru lettre par lettre pour visualiser des objets calmes sans effort de performance.
 */
object CognitiveShuffleDeck {
    private val WORDS = mapOf(
        "fr" to listOf("OLIVIER", "LANTERNE", "CABANE", "COLIBRI", "FONTAINE", "NENUPHAR", "SENTIER", "ROSIER", "BRISE", "GALET"),
        "en" to listOf("LANTERN", "MEADOW", "PEBBLE", "GARDEN", "WILLOW", "HARBOR", "ORCHARD", "BREEZE", "CEDAR", "VALLEY"),
        "es" to listOf("OLIVO", "PRADERA", "SENDERO", "BRISA", "JARDIN", "GUJARRO", "CABAÑA", "FUENTE", "CEDRO", "VALLE"),
        "de" to listOf("GARTEN", "WIESE", "BRUNNEN", "KIESEL", "WEIDE", "PFAD", "LATERNE", "HAFEN", "ZEDER", "NEBEL"),
        "pl" to listOf("OGRÓD", "ŁĄKA", "KAMYK", "ŚCIEŻKA", "WIERZBA", "LATARNIA", "BRZEG", "DOLINA", "CEDR", "GAJ"),
        "uk" to listOf("САДОК", "ЛУКА", "КАМІНЬ", "СТЕЖКА", "ВЕРБА", "ЛІХТАР", "БЕРЕГ", "ДОЛИНА", "КЕДР", "ГАЙ"),
    )

    fun words(languageCode: String = systemLanguageCode()): List<String> =
        WORDS[languageCode] ?: WORDS.getValue("en")

    fun wordAt(index: Int, languageCode: String = systemLanguageCode()): String {
        val list = words(languageCode)
        return list[((index % list.size) + list.size) % list.size]
    }

    fun letterAt(wordIndex: Int, letterIndex: Int, languageCode: String = systemLanguageCode()): Char {
        val word = wordAt(wordIndex, languageCode)
        val safe = ((letterIndex % word.length) + word.length) % word.length
        return word[safe]
    }
}
