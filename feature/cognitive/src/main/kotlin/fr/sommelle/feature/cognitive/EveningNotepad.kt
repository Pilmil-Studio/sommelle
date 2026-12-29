package fr.sommelle.feature.cognitive

import android.content.Context
import android.content.SharedPreferences

/** Clés du bloc-notes du soir. Le fichier contient aussi les habitudes cochées (« habit_N »), à ne pas effacer. */
internal object EveningNotepad {
    const val PREFS = "sommelle_evening_notepad"
    const val WORRY = "worry"
    const val ACTION = "action"
    const val PUT_AWAY = "put_away"

    /** Ce que « effacer l'inquiétude » supprime, et rien d'autre. */
    val WORRY_KEYS = listOf(WORRY, ACTION, PUT_AWAY)

    /** Clés à supprimer parmi celles du fichier. */
    fun keysToClear(allKeys: Set<String>): List<String> = allKeys.filter { it in WORRY_KEYS }

    /** Effacement de toutes les données : les habitudes cochées partent aussi. */
    fun eraseAll(prefs: SharedPreferences) = prefs.edit().clear().apply()
}

/** À appeler quand la personne efface toutes ses données : ce fichier n'est pas dans la base. */
fun eraseEveningNotepad(context: Context) =
    EveningNotepad.eraseAll(context.getSharedPreferences(EveningNotepad.PREFS, Context.MODE_PRIVATE))
