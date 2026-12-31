package fr.sommelle.shared

import fr.sommelle.core.presentation.ClinicianReport
import fr.sommelle.core.protocol.SleepFactorType

/**
 * Libellés localisés utilisés par [SleepReportPdfExporter] pour rendre un [ClinicianReport] en PDF.
 */
data class SleepReportLabels(
    val title: String,
    val nonDiagnosticBanner: String,
    val startedPrefix: String,
    val agePrefix: String,
    val pathwayPrefix: String,
    val windowPrefix: String,
    val safetyHeading: String,
    val weeksHeading: String,
    val emptyWeeks: String,
    val colInBed: String,
    val colAsleep: String,
    val colEfficiency: String,
    val colOnset: String,
    val colAwake: String,
    val colQuality: String,
    val colWindowShort: String,
    val outcomeHeading: String,
    val colBaseline: String,
    val colLast7: String,
    val factorsHeading: String,
    val factorLine: (SleepFactorType, Int, Int) -> String,
    val diaryHeading: (Int) -> String,
    val colNight: String,
    val colBed: String,
    val colOut: String,
    val disclaimer: String,
    val generatedOn: (String) -> String,
    val pageNumber: (Int) -> String,
) {
    companion object {
        fun forLanguage(languageCode: String): SleepReportLabels = when (languageCode) {
            "fr" -> FRENCH
            "es" -> SPANISH
            "de" -> GERMAN
            "pl" -> POLISH
            "uk" -> UKRAINIAN
            else -> ENGLISH
        }

        val FRENCH = SleepReportLabels(
            title = "Bilan sommeil — Sommelle",
            nonDiagnosticBanner = "Auto-observation du sommeil — document non diagnostique",
            startedPrefix = "Début du programme : ",
            agePrefix = "Tranche d'âge : ",
            pathwayPrefix = "Parcours : ",
            windowPrefix = "Fenêtre actuelle : ",
            safetyHeading = "Points de vigilance",
            weeksHeading = "Synthèse hebdomadaire",
            emptyWeeks = "Aucune semaine complète enregistrée pour le moment.",
            colInBed = "Au lit",
            colAsleep = "Sommeil",
            colEfficiency = "Effic.",
            colOnset = "Endorm.",
            colAwake = "Éveils",
            colQuality = "Qualité",
            colWindowShort = "Fenêtre",
            outcomeHeading = "Évolution (ligne de base vs 7 dernières nuits)",
            colBaseline = "Début",
            colLast7 = "7 dernières",
            factorsHeading = "Facteurs observés localement",
            factorLine = { type, k, n ->
                when (type) {
                    SleepFactorType.WAKE_VARIABILITY -> "Lever variable (> 60 min) : $k/$n nuits difficiles"
                    SleepFactorType.PRE_SLEEP_AWAKE_IN_BED -> "Éveil au lit avant extinction : $k/$n nuits difficiles"
                    SleepFactorType.MORNING_LINGER_IN_BED -> "Temps au lit après réveil : $k/$n nuits moins efficaces"
                }
            },
            diaryHeading = { count -> "Agenda détaillé ($count nuits)" },
            colNight = "Nuit",
            colBed = "Coucher",
            colOut = "Lever",
            disclaimer = "Document d'auto-observation généré localement par Sommelle (sans réseau). Ce n'est pas un dispositif médical.",
            generatedOn = { date -> "Généré le $date." },
            pageNumber = { page -> "Page $page" },
        )

        val ENGLISH = SleepReportLabels(
            title = "Sleep summary — Sommelle",
            nonDiagnosticBanner = "Self-observation sleep diary — non-diagnostic document",
            startedPrefix = "Program start: ",
            agePrefix = "Age group: ",
            pathwayPrefix = "Pathway: ",
            windowPrefix = "Current window: ",
            safetyHeading = "Safety notes",
            weeksHeading = "Weekly summary",
            emptyWeeks = "No complete week recorded yet.",
            colInBed = "In bed",
            colAsleep = "Asleep",
            colEfficiency = "Effic.",
            colOnset = "Onset",
            colAwake = "Awake",
            colQuality = "Quality",
            colWindowShort = "Window",
            outcomeHeading = "Progress (baseline vs last 7 nights)",
            colBaseline = "Baseline",
            colLast7 = "Last 7",
            factorsHeading = "Observed local patterns",
            factorLine = { type, k, n ->
                when (type) {
                    SleepFactorType.WAKE_VARIABILITY -> "Variable rise time (> 60 min): $k/$n harder nights"
                    SleepFactorType.PRE_SLEEP_AWAKE_IN_BED -> "Awake in bed before lights out: $k/$n harder nights"
                    SleepFactorType.MORNING_LINGER_IN_BED -> "Staying in bed after waking: $k/$n lower-efficiency nights"
                }
            },
            diaryHeading = { count -> "Detailed sleep diary ($count nights)" },
            colNight = "Night",
            colBed = "Bed",
            colOut = "Out",
            disclaimer = "Self-observation document generated locally by Sommelle (offline). Not a medical device.",
            generatedOn = { date -> "Generated on $date." },
            pageNumber = { page -> "Page $page" },
        )

        val SPANISH = ENGLISH.copy(
            title = "Resumen de sueño — Sommelle",
            nonDiagnosticBanner = "Autoobservación del sueño — documento no diagnóstico",
            startedPrefix = "Inicio del programa: ",
            agePrefix = "Edad: ",
            pathwayPrefix = "Itinerario: ",
            windowPrefix = "Ventana actual: ",
            safetyHeading = "Al inicio del programa",
            weeksHeading = "Resumen semanal",
            emptyWeeks = "Aún no hay una semana completa registrada.",
            colInBed = "Cama",
            colAsleep = "Sueño",
            colOnset = "Concil.",
            colAwake = "Desp.",
            colQuality = "Calidad",
            colWindowShort = "Ventana",
            outcomeHeading = "Evolución (observación vs últimas 7 noches)",
            colBaseline = "Inicio",
            colLast7 = "Últimas 7",
            factorsHeading = "Factores observados localmente",
            factorLine = { type, k, n ->
                when (type) {
                    SleepFactorType.WAKE_VARIABILITY -> "Hora de levantarse variable (> 60 min): $k/$n noches difíciles"
                    SleepFactorType.PRE_SLEEP_AWAKE_IN_BED -> "Despierto en la cama antes de apagar: $k/$n noches difíciles"
                    SleepFactorType.MORNING_LINGER_IN_BED -> "Permanecer en cama tras despertar: $k/$n noches menos eficaces"
                }
            },
            diaryHeading = { count -> "Diario detallado ($count noches)" },
            colNight = "Noche",
            colBed = "Acost.",
            colOut = "Levant.",
            disclaimer = "Autoobservación generada localmente por Sommelle (sin conexión). No es un dispositivo médico.",
            generatedOn = { date -> "Generado el $date." },
            pageNumber = { page -> "Página $page" },
        )

        val GERMAN = ENGLISH.copy(
            title = "Schlafbericht — Sommelle",
            nonDiagnosticBanner = "Selbstbeobachtung des Schlafs — kein diagnostisches Dokument",
            startedPrefix = "Programmbeginn: ",
            agePrefix = "Altersgruppe: ",
            pathwayPrefix = "Verlauf: ",
            windowPrefix = "Aktuelles Fenster: ",
            safetyHeading = "Sicherheitshinweise",
            weeksHeading = "Wochenübersicht",
            emptyWeeks = "Noch keine vollständige Woche erfasst.",
            colInBed = "Im Bett",
            colAsleep = "Schlaf",
            colEfficiency = "Effiz.",
            colOnset = "Einschl.",
            colAwake = "Wach",
            colQuality = "Qualität",
            colWindowShort = "Fenster",
            outcomeHeading = "Verlauf (Beobachtung vs. letzte 7 Nächte)",
            colBaseline = "Start",
            colLast7 = "Letzte 7",
            factorsHeading = "Lokal beobachtete Faktoren",
            factorLine = { type, k, n ->
                when (type) {
                    SleepFactorType.WAKE_VARIABILITY -> "Schwankende Aufstehzeit (> 60 Min.): $k/$n schwierige Nächte"
                    SleepFactorType.PRE_SLEEP_AWAKE_IN_BED -> "Wach im Bett vor dem Lichtausmachen: $k/$n schwierige Nächte"
                    SleepFactorType.MORNING_LINGER_IN_BED -> "Liegenbleiben nach dem Aufwachen: $k/$n weniger effiziente Nächte"
                }
            },
            diaryHeading = { count -> "Detailliertes Tagebuch ($count Nächte)" },
            colNight = "Nacht",
            colBed = "Bett",
            colOut = "Auf",
            disclaimer = "Selbstbeobachtung, lokal von Sommelle erstellt (offline). Kein Medizinprodukt.",
            generatedOn = { date -> "Erstellt am $date." },
            pageNumber = { page -> "Seite $page" },
        )

        val POLISH = ENGLISH.copy(
            title = "Podsumowanie snu — Sommelle",
            nonDiagnosticBanner = "Samoobserwacja snu — dokument niediagnostyczny",
            startedPrefix = "Początek programu: ",
            agePrefix = "Wiek: ",
            pathwayPrefix = "Ścieżka: ",
            windowPrefix = "Bieżące okno: ",
            safetyHeading = "Uwagi bezpieczeństwa",
            weeksHeading = "Podsumowanie tygodniowe",
            emptyWeeks = "Brak pełnego tygodnia do wyświetlenia.",
            colInBed = "W łóżku",
            colAsleep = "Sen",
            colEfficiency = "Efekt.",
            colOnset = "Zasyp.",
            colAwake = "Wybudz.",
            colQuality = "Jakość",
            colWindowShort = "Okno",
            outcomeHeading = "Zmiana (obserwacja vs ostatnie 7 nocy)",
            colBaseline = "Początek",
            colLast7 = "Ostatnie 7",
            factorsHeading = "Lokalnie obserwowane czynniki",
            factorLine = { type, k, n ->
                when (type) {
                    SleepFactorType.WAKE_VARIABILITY -> "Zmienna pora wstawania (> 60 min): $k/$n trudniejszych nocy"
                    SleepFactorType.PRE_SLEEP_AWAKE_IN_BED -> "Czuwanie przed zgaszeniem światła: $k/$n trudniejszych nocy"
                    SleepFactorType.MORNING_LINGER_IN_BED -> "Pozostawanie w łóżku po przebudzeniu: $k/$n mniej efektywnych nocy"
                }
            },
            diaryHeading = { count -> "Szczegółowy dziennik ($count nocy)" },
            colNight = "Noc",
            colBed = "Sen",
            colOut = "Pobudka",
            disclaimer = "Dokument samoobserwacji wygenerowany lokalnie przez Sommelle (offline). Nie jest wyrobem medycznym.",
            generatedOn = { date -> "Wygenerowano $date." },
            pageNumber = { page -> "Strona $page" },
        )

        val UKRAINIAN = ENGLISH.copy(
            title = "Підсумок сну — Sommelle",
            nonDiagnosticBanner = "Самоспостереження сну — недіагностичний документ",
            startedPrefix = "Початок програми: ",
            agePrefix = "Вік: ",
            pathwayPrefix = "Маршрут: ",
            windowPrefix = "Поточне вікно: ",
            safetyHeading = "Примітки безпеки",
            weeksHeading = "Тижневий підсумок",
            emptyWeeks = "Поки що немає повного тижня.",
            colInBed = "У ліжку",
            colAsleep = "Сон",
            colEfficiency = "Ефект.",
            colOnset = "Засин.",
            colAwake = "Пробудж.",
            colQuality = "Якість",
            colWindowShort = "Вікно",
            outcomeHeading = "Динаміка (спостереження vs останні 7 ночей)",
            colBaseline = "Старт",
            colLast7 = "Останні 7",
            factorsHeading = "Локально виявлені чинники",
            factorLine = { type, k, n ->
                when (type) {
                    SleepFactorType.WAKE_VARIABILITY -> "Змінний час підйому (> 60 хв): $k/$n складніших ночей"
                    SleepFactorType.PRE_SLEEP_AWAKE_IN_BED -> "Неспання до вимкнення світла: $k/$n складніших ночей"
                    SleepFactorType.MORNING_LINGER_IN_BED -> "Перебування в ліжку після пробудження: $k/$n менш ефективних ночей"
                }
            },
            diaryHeading = { count -> "Детальний щоденник ($count ночей)" },
            colNight = "Ніч",
            colBed = "Сон",
            colOut = "Підйом",
            disclaimer = "Документ самоспостереження, створений локально в Sommelle (офлайн). Не є медичним виробом.",
            generatedOn = { date -> "Сформовано $date." },
            pageNumber = { page -> "Сторінка $page" },
        )
    }
}

/**
 * Génère le résumé PDF A4 d'un [ClinicianReport] localement sur l'appareil et retourne le chemin du fichier écrit.
 */
interface SleepReportPdfExporter {
    fun exportPdf(report: ClinicianReport, labels: SleepReportLabels): String
}
