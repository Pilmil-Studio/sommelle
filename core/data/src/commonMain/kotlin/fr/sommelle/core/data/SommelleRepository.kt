package fr.sommelle.core.data

import fr.sommelle.core.model.*

import fr.sommelle.core.data.backup.BackupData
import fr.sommelle.core.data.backup.InvalidBackupException
import fr.sommelle.core.data.backup.SommelleBackup
import fr.sommelle.core.data.db.SommelleDao
import fr.sommelle.core.data.db.DaytimeImpactEntity
import fr.sommelle.core.data.db.ModuleProgressEntity
import fr.sommelle.core.data.db.SettingsEntity
import fr.sommelle.core.data.db.WeeklyCheckEntity
import fr.sommelle.core.presentation.CognitiveModule
import fr.sommelle.core.presentation.DaytimeImpact
import fr.sommelle.core.presentation.DiaryCsv
import fr.sommelle.core.presentation.ProgramEngine
import fr.sommelle.core.presentation.ReminderSettings
import fr.sommelle.core.presentation.StoredWindow
import fr.sommelle.core.presentation.WindowStep
import fr.sommelle.core.protocol.PeriodSummary
import fr.sommelle.core.protocol.ProtocolConfig
import fr.sommelle.core.protocol.RestrictionProfile
import fr.sommelle.core.protocol.ScreeningEvaluator
import fr.sommelle.core.protocol.SleepWindowCalculator
import fr.sommelle.core.protocol.WindowChange
import fr.sommelle.core.protocol.WindowDecision
import fr.sommelle.core.model.DiaryEntry
import fr.sommelle.core.model.ScreeningAnswers
import fr.sommelle.core.model.ScreeningResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn
import kotlin.time.Duration

/** Implémenté par l'application : donne accès au dépôt là où l'injection n'est pas possible (tâches de fond). */
interface SommelleRepositoryProvider {
    val repository: SommelleRepository
}

/** Le programme en cours, tel qu'enregistré. */
data class Program(
    val startDate: LocalDate,
    val answers: ScreeningAnswers,
    val screening: ScreeningResult,
    val wakeTime: LocalTime?,
)

/** Tout ce que les écrans affichent, lu en une fois. */
data class ProgramSnapshot(
    val program: Program,
    val entries: List<DiaryEntry>,
    val windows: List<StoredWindow>,
    /** Réponses à la question hebdomadaire sur la somnolence, par date de bilan (true : somnolence déclarée). */
    val sleepinessChecks: Map<LocalDate, Boolean> = emptyMap(),
)

/** Synthèse de la semaine d'observation pour le sas de transition vers la restriction (Semaine 2). */
data class BaselineTransitionInfo(
    val summary: PeriodSummary,
    val profile: RestrictionProfile?,
    val suggestedWakeTime: LocalTime?,
    val prescribedDuration: Duration,
)

/**
 * Point d'accès unique aux données, toutes stockées sur le téléphone.
 * Aucune méthode n'envoie quoi que ce soit sur le réseau.
 */
class SommelleRepository(
    private val dao: SommelleDao,
    private val clock: Clock = Clock.System,
    private val config: ProtocolConfig = ProtocolConfig.DEFAULT,
    private val timeZone: TimeZone = TimeZone.currentSystemDefault(),
) {
    private val evaluator = ScreeningEvaluator(config)
    private val engine = ProgramEngine(config)
    private val calculator = SleepWindowCalculator(config)

    fun today(): LocalDate = clock.todayIn(timeZone)

    fun now(): LocalTime = clock.now().toLocalDateTime(timeZone).time

    /** null tant que le questionnaire d'entrée n'a pas été rempli. */
    val snapshot: Flow<ProgramSnapshot?> =
        combine(dao.program(), dao.entries(), dao.windows(), dao.weeklyChecks()) { p, e, w, c ->
            p?.let {
                val answers = it.answers()
                val checks = c.associate { check -> check.reviewDate to check.sleepinessReported }
                ProgramSnapshot(
                    program = Program(it.startDate, answers, evaluator.evaluate(answers), it.wakeTime),
                    entries = e.map { entity -> entity.toModel() },
                    windows = w.map { entity -> entity.toModel().copy(sleepinessReported = checks[entity.effectiveFrom] == true) },
                    sleepinessChecks = checks,
                )
            }
        }

    fun evaluate(answers: ScreeningAnswers): ScreeningResult = evaluator.evaluate(answers)

    /** Démarre le programme aujourd'hui. Les nuits déjà saisies, s'il y en a, sont conservées. */
    suspend fun startProgram(answers: ScreeningAnswers) {
        dao.upsertProgram(answers.toEntity(startDate = today(), wakeTime = null))
    }

    suspend fun setWakeTime(time: LocalTime) {
        val current = dao.programOnce() ?: return
        dao.upsertProgram(current.copy(wakeTime = time))
    }

    /** Calcule les repères de la semaine d'observation pour l'écran de transition vers la restriction. */
    suspend fun baselineTransitionInfo(): BaselineTransitionInfo? {
        val program = dao.programOnce() ?: return null
        val screening = evaluator.evaluate(program.answers())
        val profile = RestrictionProfile.from(config, screening)
        val entries = dao.entriesOnce().map { it.toModel() }
        val baselineEnd = program.startDate.plusDays(config.baselineDays.toLong())
        val baselineNights = entries.filter { it.nightOf >= program.startDate && it.nightOf < baselineEnd }
        val summary = PeriodSummary.of(baselineNights) ?: PeriodSummary.of(entries) ?: return null
        val suggested = calculator.suggestWakeTime(baselineNights.ifEmpty { entries })
        val rawMinutes = ((summary.meanTotalSleepTime.toMinutes() + 14) / 15) * 15
        val rawDuration = Duration.ofMinutes(rawMinutes)
        val duration = if (profile != null) {
            rawDuration.coerceAtLeast(profile.minimumWindow).coerceAtMost(config.maximumWindow)
        } else {
            rawDuration
        }
        return BaselineTransitionInfo(
            summary = summary,
            profile = profile,
            suggestedWakeTime = suggested,
            prescribedDuration = duration,
        )
    }

    suspend fun entry(nightOf: LocalDate): DiaryEntry? = dao.entry(nightOf)?.toModel()

    suspend fun previousEntry(nightOf: LocalDate): DiaryEntry? = dao.entryBefore(nightOf)?.toModel()

    suspend fun saveEntry(entry: DiaryEntry) = dao.upsertEntry(entry.toEntity())

    /** Restaure les nuits issues d'un fichier CSV exporté par Sommelle et recalcule les fenêtres. */
    suspend fun importCsv(content: String): Int {
        val parsed = DiaryCsv.parse(content)
        if (parsed.isNotEmpty()) {
            dao.upsertEntries(parsed.map { it.toEntity() })
            synchronize()
        }
        return parsed.size
    }

    /**
     * Enregistre les fenêtres dues (fenêtre initiale et, si [autoApplyWeekly] vaut true, ajustements
     * hebdomadaires), puis renvoie l'étape en cours. Les écrans passent false afin d'exiger une
     * validation manuelle explicite de toute nouvelle fenêtre hebdomadaire.
     */
    suspend fun synchronize(autoApplyWeekly: Boolean = true): WindowStep? {
        val program = dao.programOnce() ?: return null
        val screening = evaluator.evaluate(program.answers())
        repeat(MAX_CATCH_UP_WEEKS) {
            val step = engine.windowStep(
                today = today(),
                startDate = program.startDate,
                screening = screening,
                entries = dao.entriesOnce().map { it.toModel() },
                windows = dao.windowsOnce().map { it.toModel().window },
                wakeTime = program.wakeTime,
                sleepinessChecks = dao.weeklyChecksOnce().associate { it.reviewDate to it.sleepinessReported },
            )
            when (step) {
                is WindowStep.NewInitialWindow -> dao.upsertWindow(step.window.toEntity(change = null))
                is WindowStep.NewWeeklyDecision -> if (autoApplyWeekly) {
                    dao.upsertWindow(step.decision.window.toEntity(step.decision.change))
                } else {
                    return step
                }
                else -> return step
            }
        }
        return null
    }

    /** Valide manuellement la fenêtre hebdomadaire proposée par le moteur. */
    suspend fun confirmWeeklyWindow(decision: WindowDecision) {
        dao.upsertWindow(decision.window.toEntity(decision.change))
    }

    /** Maintient manuellement la fenêtre actuelle pour la nouvelle semaine (sans appliquer la proposition). */
    suspend fun keepCurrentWindowForWeek(current: SleepWindow, effectiveFrom: LocalDate) {
        val kept = current.copy(effectiveFrom = effectiveFrom)
        dao.upsertWindow(kept.toEntity(WindowChange.UNCHANGED_IN_TARGET_RANGE))
    }

    /**
     * Enregistre la réponse à la question hebdomadaire sur la somnolence, puis calcule l'étape en attente :
     * avec « oui », la fenêtre n'est pas réduite cette semaine-là.
     */
    suspend fun answerSleepinessCheck(reviewDate: LocalDate, sleepinessReported: Boolean, autoApplyWeekly: Boolean = true) {
        dao.upsertWeeklyCheck(WeeklyCheckEntity(reviewDate, sleepinessReported))
        synchronize(autoApplyWeekly = autoApplyWeekly)
    }

    // Réglages des rappels

    val reminderSettings: Flow<ReminderSettings> = dao.settings().map { it?.toModel() ?: ReminderSettings() }

    suspend fun reminderSettingsOnce(): ReminderSettings = dao.settingsOnce()?.toModel() ?: ReminderSettings()

    suspend fun saveReminderSettings(settings: ReminderSettings) = dao.upsertSettings(
        SettingsEntity(
            morningReminder = settings.morningEnabled,
            morningTime = settings.morningTime,
            eveningReminder = settings.eveningEnabled,
        ),
    )

    // Modules cognitifs

    val completedModules: Flow<Set<CognitiveModule>> = dao.moduleProgress().map { rows ->
        rows.mapNotNull { row -> CognitiveModule.entries.firstOrNull { it.name == row.module } }.toSet()
    }

    suspend fun completeModule(module: CognitiveModule) =
        dao.upsertModuleProgress(ModuleProgressEntity(module = module.name, completedOn = today()))

    // Ressenti de la journée

    val daytimeImpacts: Flow<List<DaytimeImpact>> = dao.daytimeImpacts().map { rows -> rows.map { DaytimeImpact(it.date, it.score) } }

    suspend fun daytimeImpactsOnce(): List<DaytimeImpact> = dao.daytimeImpactsOnce().map { DaytimeImpact(it.date, it.score) }

    suspend fun saveDaytimeImpact(score: Int) = dao.upsertDaytimeImpact(DaytimeImpactEntity(date = today(), score = score))

    // Sauvegarde complète

    /** Document JSON de la sauvegarde complète : toutes les tables de la base, plus les [preferences] fournies. */
    suspend fun exportBackup(preferences: Map<String, String> = emptyMap()): String =
        SommelleBackup.encode(
            BackupData(
                program = dao.programOnce(),
                diaryEntries = dao.entriesOnce(),
                sleepWindows = dao.windowsOnce(),
                settings = dao.settingsOnce(),
                moduleProgress = dao.moduleProgress().first(),
                daytimeImpacts = dao.daytimeImpactsOnce(),
                weeklyChecks = dao.weeklyChecksOnce(),
                preferences = preferences,
            ),
            exportedAt = clock.now().toString(),
        )

    /**
     * Remplace toutes les données par celles d'une sauvegarde déjà lue et vérifiée
     * (voir [SommelleBackup.decode], qui lève [InvalidBackupException] avant toute écriture), en une transaction.
     */
    suspend fun restoreBackup(data: BackupData) {
        dao.replaceAll(
            program = data.program,
            entries = data.diaryEntries,
            windows = data.sleepWindows,
            settings = data.settings,
            modules = data.moduleProgress,
            impacts = data.daytimeImpacts,
            checks = data.weeklyChecks,
        )
    }

    /** Effacement complet, en un geste depuis les réglages (documentation/architecture.md, section « Données »). */
    suspend fun eraseEverything() {
        dao.deleteWindows()
        dao.deleteEntries()
        dao.deleteProgram()
        dao.deleteSettings()
        dao.deleteModuleProgress()
        dao.deleteDaytimeImpacts()
        dao.deleteWeeklyChecks()
    }

    private fun SettingsEntity.toModel() = ReminderSettings(
        morningEnabled = morningReminder,
        morningTime = morningTime,
        eveningEnabled = eveningReminder,
    )

    companion object {
        private const val MAX_CATCH_UP_WEEKS = 104
    }
}
