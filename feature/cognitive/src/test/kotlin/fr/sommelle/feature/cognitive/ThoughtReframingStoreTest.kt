package fr.sommelle.feature.cognitive

import android.content.SharedPreferences
import fr.sommelle.core.model.of
import fr.sommelle.core.presentation.CognitiveDistortion
import fr.sommelle.core.presentation.ThoughtRecord
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ThoughtReframingStoreTest {

    @Test
    fun `ajoute lit et vide les fiches de pensee dans un fichier dedie`() {
        val prefs = InMemoryPrefs()
        val first = ThoughtRecord(
            id = "1",
            createdOn = LocalDate.of(2026, 12, 28),
            automaticThought = "Je ne vais jamais dormir.",
            distortion = CognitiveDistortion.FORTUNE_TELLING,
            facts = "Je finis par m'endormir chaque nuit.",
            balancedThought = "Le sommeil prend parfois plus de temps.",
        )
        val second = first.copy(id = "2", createdOn = LocalDate.of(2026, 12, 29), automaticThought = "Demain sera fichu.")

        ThoughtReframingStore.add(prefs, first)
        val afterSecond = ThoughtReframingStore.add(prefs, second)

        assertEquals(listOf(second, first), afterSecond)
        assertEquals(listOf(second, first), ThoughtReframingStore.load(prefs))

        ThoughtReframingStore.clear(prefs)
        assertTrue(ThoughtReframingStore.load(prefs).isEmpty())
    }
}

private class InMemoryPrefs : SharedPreferences {
    private val map = mutableMapOf<String, Any?>()

    override fun getAll(): Map<String, *> = map.toMap()
    override fun getString(key: String?, defValue: String?): String? = map[key] as? String ?: defValue
    override fun getStringSet(key: String?, defValues: MutableSet<String>?): MutableSet<String>? = defValues
    override fun getInt(key: String?, defValue: Int): Int = map[key] as? Int ?: defValue
    override fun getLong(key: String?, defValue: Long): Long = map[key] as? Long ?: defValue
    override fun getFloat(key: String?, defValue: Float): Float = map[key] as? Float ?: defValue
    override fun getBoolean(key: String?, defValue: Boolean): Boolean = map[key] as? Boolean ?: defValue
    override fun contains(key: String?): Boolean = map.containsKey(key)
    override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
    override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit

    override fun edit(): SharedPreferences.Editor = object : SharedPreferences.Editor {
        private var shouldClear = false
        private val pending = mutableMapOf<String, Any?>()

        override fun putString(key: String, value: String?) = apply { pending[key] = value }
        override fun putStringSet(key: String, values: MutableSet<String>?) = apply { pending[key] = values }
        override fun putInt(key: String, value: Int) = apply { pending[key] = value }
        override fun putLong(key: String, value: Long) = apply { pending[key] = value }
        override fun putFloat(key: String, value: Float) = apply { pending[key] = value }
        override fun putBoolean(key: String, value: Boolean) = apply { pending[key] = value }
        override fun remove(key: String) = apply { pending[key] = null }
        override fun clear() = apply { shouldClear = true }

        override fun apply() {
            if (shouldClear) map.clear()
            pending.forEach { (k, v) -> if (v == null) map.remove(k) else map[k] = v }
        }

        override fun commit(): Boolean {
            apply()
            return true
        }
    }
}
