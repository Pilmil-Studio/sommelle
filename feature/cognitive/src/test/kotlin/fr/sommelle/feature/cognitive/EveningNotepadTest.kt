package fr.sommelle.feature.cognitive

import android.content.SharedPreferences
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class EveningNotepadTest {

    private val stored = mapOf<String, Any>(
        "worry" to "inquiétude fabriquée",
        "action" to "action fabriquée",
        "put_away" to true,
        "habit_0" to true,
        "habit_3" to true,
    )

    @Test
    fun `effacer l inquietude garde les habitudes cochees`() {
        val cleared = EveningNotepad.keysToClear(stored.keys)

        assertEquals(setOf("worry", "action", "put_away"), cleared.toSet())
        assertFalse(cleared.any { it.startsWith("habit_") })
    }

    @Test
    fun `l effacement complet vide aussi les habitudes cochees`() {
        val prefs = MemoryPreferences(stored)

        EveningNotepad.eraseAll(prefs)

        assertEquals(emptyMap<String, Any?>(), prefs.all)
    }
}

/** Seules les lectures globales et la vidange sont simulées : le reste échoue s'il est appelé. */
private class MemoryPreferences(initial: Map<String, Any>) : SharedPreferences {
    private val values = initial.toMutableMap()

    override fun getAll(): Map<String, *> = values.toMap()

    override fun edit(): SharedPreferences.Editor = object : SharedPreferences.Editor {
        private var clear = false

        override fun clear() = apply { clear = true }
        override fun apply() {
            if (clear) values.clear()
        }

        override fun commit(): Boolean {
            apply()
            return true
        }

        override fun putString(key: String?, value: String?) = unused()
        override fun putStringSet(key: String?, values: MutableSet<String>?) = unused()
        override fun putInt(key: String?, value: Int) = unused()
        override fun putLong(key: String?, value: Long) = unused()
        override fun putFloat(key: String?, value: Float) = unused()
        override fun putBoolean(key: String?, value: Boolean) = unused()
        override fun remove(key: String?) = unused()
    }

    override fun getString(key: String?, defValue: String?) = unused()
    override fun getStringSet(key: String?, defValues: MutableSet<String>?) = unused()
    override fun getInt(key: String?, defValue: Int) = unused()
    override fun getLong(key: String?, defValue: Long) = unused()
    override fun getFloat(key: String?, defValue: Float) = unused()
    override fun getBoolean(key: String?, defValue: Boolean) = unused()
    override fun contains(key: String?) = unused()
    override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) = unused()
    override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) = unused()

    private fun unused(): Nothing = error("non simulé")
}
