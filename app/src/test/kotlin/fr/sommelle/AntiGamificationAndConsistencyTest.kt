package fr.sommelle

import java.io.File
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Garde-fous automatisés : zéro gamification, cohérence de la durée (1 semaine d'observation
 * + 6 semaines de programme = 7 semaines au total), absence d'emoji, écran de nuit sans horloge
 * et politique de sauvegarde hors ligne cohérente.
 */
class AntiGamificationAndConsistencyTest {

    private fun repoRoot(): File {
        var dir = File(System.getProperty("user.dir") ?: ".").absoluteFile
        repeat(5) {
            if (File(dir, "settings.gradle.kts").exists()) return dir
            dir = dir.parentFile ?: return@repeat
        }
        error("Racine du dépôt introuvable depuis ${System.getProperty("user.dir")}")
    }

    private fun allStringResources(root: File): List<File> =
        listOf("app", "core", "feature")
            .map { File(root, it) }
            .filter(File::exists)
            .flatMap { base ->
                base.walkTopDown()
                    .filter { it.isFile && it.name == "strings.xml" && "/res/" in it.invariantSeparatorsPath && "/build/" !in it.invariantSeparatorsPath }
                    .toList()
            }

    @Test
    fun `aucun vocabulaire de gamification dans les ressources des six langues`() {
        val root = repoRoot()
        val forbidden = Regex(
            pattern = """\b(badge|badges|unlock|unlocked|unlocks|débloqu\w*|debloqu\w*|freischalt\w*|odblok\w*|розблок\w*|desbloque\w*|streak|streaks|trophée|trophy|récompense|reward|leaderboard|classement)\b""",
            option = RegexOption.IGNORE_CASE,
        )
        val violations = mutableListOf<String>()
        allStringResources(root).forEach { file ->
            file.readLines().forEachIndexed { idx, line ->
                val match = forbidden.find(line)
                if (match != null) {
                    violations += "${file.relativeTo(root)}:${idx + 1} -> ${match.value}"
                }
            }
        }
        assertTrue(violations.isEmpty(), "Termes de gamification détectés :\n${violations.joinToString("\n")}")
    }

    @Test
    fun `la duree distingue la semaine d observation et les six semaines de programme`() {
        val root = repoRoot()
        val forbiddenPhrases = listOf(
            "6-to-8-week",
            "6 à 8 semaines",
            "UN PROGRAMME EN 6 SEMAINES",
            "A 6-WEEK PROGRAM",
            "programme en 6 semaines",
            "over a six-week program",
            "The 6-week program is complete",
            "Das 6-Wochen-Programm",
            "El programa de 6 semanas",
            "Program 6 tygodni",
            "6-тижневу програму",
            "Complete 6-week CBT-I insomnia protocol",
            "Protocole complet de TCC-I en 6 semaines",
        )
        val files = allStringResources(root) +
            listOf(File(root, "README.md"), File(root, "README.en.md")) +
            File(root, "fastlane/metadata").walkTopDown().filter { it.isFile && it.extension == "txt" }.toList()

        val violations = mutableListOf<String>()
        files.filter(File::exists).forEach { file ->
            val content = file.readText()
            forbiddenPhrases.forEach { phrase ->
                if (content.contains(phrase, ignoreCase = true)) {
                    violations += "${file.relativeTo(root)} -> '$phrase'"
                }
            }
        }
        assertTrue(violations.isEmpty(), "Formulations de durée ambiguës détectées :\n${violations.joinToString("\n")}")
    }

    @Test
    fun `aucun emoji dans les ressources texte des six langues`() {
        val root = repoRoot()
        val emojiRanges = Regex("""[\x{1F300}-\x{1FAFF}\x{2600}-\x{27BF}]""")
        val violations = mutableListOf<String>()
        allStringResources(root).forEach { file ->
            file.readLines().forEachIndexed { idx, line ->
                if (emojiRanges.containsMatchIn(line)) {
                    violations += "${file.relativeTo(root)}:${idx + 1}"
                }
            }
        }
        assertTrue(violations.isEmpty(), "Emojis détectés dans :\n${violations.joinToString("\n")}")
    }

    @Test
    fun `l ecran de nuit n affiche ni heure ni decompte numerique`() {
        val root = repoRoot()
        val nightStrings = File(root, "feature/night/src/main/res").walkTopDown()
            .filter { it.isFile && it.name == "strings.xml" }
            .toList()
        assertTrue(nightStrings.size >= 6)
        val clockPattern = Regex("""\b([01]?\d|2[0-3]):[0-5]\d\b|%[0-9]\$[ds]|countdown|décompte|decompte""", RegexOption.IGNORE_CASE)
        val violations = mutableListOf<String>()
        nightStrings.forEach { file ->
            file.readLines().forEachIndexed { idx, line ->
                val match = clockPattern.find(line)
                if (match != null) {
                    violations += "${file.relativeTo(root)}:${idx + 1} -> ${match.value}"
                }
            }
        }
        assertTrue(violations.isEmpty(), "Motif d'heure ou de décompte dans l'écran de nuit :\n${violations.joinToString("\n")}")
    }

    @Test
    fun `le manifeste interdit la sauvegarde cloud et toute permission reseau`() {
        val root = repoRoot()
        val manifest = File(root, "app/src/main/AndroidManifest.xml").readText()
        assertTrue(manifest.contains("""android:allowBackup="false""""), "allowBackup doit être fixé à false")
        assertTrue(manifest.contains("""android:fullBackupContent="false""""), "fullBackupContent doit être fixé à false")
        assertFalse(manifest.contains("android.permission.INTERNET"), "Aucune permission INTERNET autorisée")
        assertFalse(manifest.contains("allowAutoBackup"), "Aucun placeholder permettant de réactiver allowBackup")

        val rules = File(root, "app/src/main/res/xml/data_extraction_rules.xml").readText()
        val cloudBlock = rules.substringAfter("<cloud-backup>").substringBefore("</cloud-backup>")
        assertTrue(cloudBlock.contains("""<exclude domain="database" />"""))
        assertTrue(cloudBlock.contains("""<exclude domain="sharedpref" />"""))
        assertTrue(cloudBlock.contains("""<exclude domain="file" />"""))
    }
}
