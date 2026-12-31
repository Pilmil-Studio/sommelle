package fr.sommelle.feature.settings

import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/**
 * Construit un lien mailto de retour volontaire contenant uniquement le destinataire et le sujet,
 * sans aucun corps prérempli ni donnée de sommeil.
 */
object FeedbackMailto {
    const val RECIPIENT = "contact@pilmil.org"
    const val DEFAULT_SUBJECT = "Sommelle"

    fun buildUri(subject: String = DEFAULT_SUBJECT): String {
        val cleanSubject = subject.trim().ifEmpty { DEFAULT_SUBJECT }
        val encoded = URLEncoder.encode(cleanSubject, StandardCharsets.UTF_8.name())
            .replace("+", "%20")
        return "mailto:$RECIPIENT?subject=$encoded"
    }
}
