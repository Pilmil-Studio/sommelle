package fr.sommelle.feature.cognitive

import android.content.SharedPreferences
import fr.sommelle.core.presentation.ThoughtRecord
import fr.sommelle.core.presentation.ThoughtRecordCodec

/**
 * Stockage local dédié aux fiches de restructuration cognitive.
 * Fichier volontairement distinct du bloc-notes du soir pour éviter tout couplage.
 */
object ThoughtReframingStore {
    const val PREFS_NAME = "sommelle_thought_records"
    const val KEY_RECORDS = "records_json"

    fun load(prefs: SharedPreferences): List<ThoughtRecord> =
        ThoughtRecordCodec.decode(prefs.getString(KEY_RECORDS, null))

    fun add(prefs: SharedPreferences, record: ThoughtRecord): List<ThoughtRecord> {
        val next = (listOf(record) + load(prefs)).take(ThoughtRecordCodec.MAX_RECORDS)
        prefs.edit().putString(KEY_RECORDS, ThoughtRecordCodec.encode(next)).apply()
        return next
    }

    fun clear(prefs: SharedPreferences) {
        prefs.edit().clear().apply()
    }
}
