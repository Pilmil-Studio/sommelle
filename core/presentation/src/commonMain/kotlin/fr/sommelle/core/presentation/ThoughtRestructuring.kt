package fr.sommelle.core.presentation

import kotlinx.datetime.LocalDate

/**
 * Pièges de pensée fréquents dans l'insomnie chronique (Harvey, 2002 ; Morin & Espie, 2003).
 * Support pédagogique local : ne constitue pas un diagnostic.
 */
enum class CognitiveDistortion {
    CATASTROPHIZING,
    ALL_OR_NOTHING,
    FORTUNE_TELLING,
    LOSS_OF_CONTROL,
    OVERGENERALIZATION,
}

/** Une fiche locale de restructuration cognitive guidée. */
data class ThoughtRecord(
    val id: String,
    val createdOn: LocalDate,
    val automaticThought: String,
    val distortion: CognitiveDistortion?,
    val facts: String,
    val balancedThought: String,
)

/**
 * Encodage/décodage JSON déterministe et borné des fiches de pensée (pur Kotlin, sans réseau).
 */
object ThoughtRecordCodec {
    const val MAX_RECORDS = 50

    fun encode(records: List<ThoughtRecord>): String {
        val bounded = records.take(MAX_RECORDS)
        return bounded.joinToString(prefix = "[", postfix = "]", separator = ",") { r ->
            buildString {
                append('{')
                append("\"id\":").append(quote(r.id)).append(',')
                append("\"createdOn\":").append(quote(r.createdOn.toString())).append(',')
                append("\"automaticThought\":").append(quote(r.automaticThought)).append(',')
                append("\"distortion\":").append(r.distortion?.let { quote(it.name) } ?: "null").append(',')
                append("\"facts\":").append(quote(r.facts)).append(',')
                append("\"balancedThought\":").append(quote(r.balancedThought))
                append('}')
            }
        }
    }

    fun decode(raw: String?): List<ThoughtRecord> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val parser = JsonReader(raw)
            parser.readArray()
                .mapNotNull { obj ->
                    val map = obj as? Map<*, *> ?: return@mapNotNull null
                    val id = (map["id"] as? String)?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                    val dateStr = map["createdOn"] as? String ?: return@mapNotNull null
                    val date = runCatching { LocalDate.parse(dateStr) }.getOrNull() ?: return@mapNotNull null
                    val thought = map["automaticThought"] as? String ?: return@mapNotNull null
                    val distortionName = map["distortion"] as? String
                    val distortion = distortionName?.let { name -> CognitiveDistortion.entries.firstOrNull { it.name == name } }
                    val facts = map["facts"] as? String ?: ""
                    val balanced = map["balancedThought"] as? String ?: ""
                    ThoughtRecord(
                        id = id,
                        createdOn = date,
                        automaticThought = thought,
                        distortion = distortion,
                        facts = facts,
                        balancedThought = balanced,
                    )
                }
                .take(MAX_RECORDS)
        }.getOrElse { emptyList() }
    }

    private fun quote(value: String): String = buildString(value.length + 2) {
        append('"')
        value.forEach { c ->
            when (c) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> if (c.code < 0x20) {
                    append("\\u")
                    append(c.code.toString(16).padStart(4, '0'))
                } else {
                    append(c)
                }
            }
        }
        append('"')
    }

    private class JsonReader(private val s: String) {
        private var pos = 0

        fun readArray(): List<Any?> {
            skipWs()
            expect('[')
            val items = mutableListOf<Any?>()
            skipWs()
            if (peek() == ']') {
                pos++
                return items
            }
            while (true) {
                skipWs()
                items += readValue()
                skipWs()
                when (next()) {
                    ',' -> continue
                    ']' -> return items
                    else -> error("virgule ou ] attendu")
                }
            }
        }

        private fun readObject(): Map<String, Any?> {
            expect('{')
            val map = linkedMapOf<String, Any?>()
            skipWs()
            if (peek() == '}') {
                pos++
                return map
            }
            while (true) {
                skipWs()
                val key = readString()
                skipWs()
                expect(':')
                skipWs()
                map[key] = readValue()
                skipWs()
                when (next()) {
                    ',' -> continue
                    '}' -> return map
                    else -> error("virgule ou } attendu")
                }
            }
        }

        private fun readValue(): Any? = when (peek()) {
            '"' -> readString()
            '{' -> readObject()
            '[' -> readArray()
            'n' -> {
                expectLiteral("null")
                null
            }
            else -> error("valeur JSON non supportée à la position $pos")
        }

        private fun readString(): String {
            expect('"')
            return buildString {
                while (pos < s.length) {
                    val c = s[pos++]
                    when (c) {
                        '"' -> return toString()
                        '\\' -> {
                            val esc = next()
                            when (esc) {
                                '"' -> append('"')
                                '\\' -> append('\\')
                                '/' -> append('/')
                                'n' -> append('\n')
                                'r' -> append('\r')
                                't' -> append('\t')
                                'u' -> {
                                    val hex = s.substring(pos, pos + 4)
                                    pos += 4
                                    append(hex.toInt(16).toChar())
                                }
                                else -> append(esc)
                            }
                        }
                        else -> append(c)
                    }
                }
                error("chaîne non fermée")
            }
        }

        private fun skipWs() {
            while (pos < s.length && s[pos].isWhitespace()) pos++
        }

        private fun peek(): Char = if (pos < s.length) s[pos] else error("fin inattendue")
        private fun next(): Char = if (pos < s.length) s[pos++] else error("fin inattendue")
        private fun expect(c: Char) {
            if (next() != c) error("$c attendu à $pos")
        }

        private fun expectLiteral(literal: String) {
            if (!s.startsWith(literal, pos)) error("$literal attendu à $pos")
            pos += literal.length
        }
    }
}
