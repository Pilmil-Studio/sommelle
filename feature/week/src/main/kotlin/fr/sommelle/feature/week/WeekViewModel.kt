package fr.sommelle.feature.week

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.sommelle.core.data.SommelleRepository
import fr.sommelle.core.model.SleepWindow
import fr.sommelle.core.presentation.OutcomeRow
import fr.sommelle.core.presentation.ProgramEngine
import fr.sommelle.core.presentation.ProgramHistory
import fr.sommelle.core.presentation.ProgramOutcome
import fr.sommelle.core.presentation.Texts
import fr.sommelle.core.presentation.WeekBar
import fr.sommelle.core.presentation.WeekChart
import fr.sommelle.core.presentation.WeeklyReport
import fr.sommelle.core.presentation.WindowStep
import fr.sommelle.core.protocol.EfficiencyTrend
import fr.sommelle.core.protocol.NightMetrics
import fr.sommelle.core.protocol.ProgramPlanner
import fr.sommelle.core.protocol.SleepFactorType
import fr.sommelle.core.protocol.SleepInsightsAnalyzer
import fr.sommelle.core.protocol.WindowChange
import fr.sommelle.core.protocol.WindowDecision
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

data class MotivatingNightUi(
    val dateLabel: String,
    val timeInBed: String,
    val totalSleep: String,
    val efficiency: String,
)

data class FactorUi(
    val type: SleepFactorType,
    val affectedNights: Int,
    val exposedNights: Int,
)

data class SleepInsightsUi(
    val analyzedNights: Int,
    val hasEnoughDataForFactors: Boolean,
    val trend: EfficiencyTrend?,
    val smoothedEfficiency: String?,
    val factors: List<FactorUi>,
)

data class WindowProposalUi(
    val previous: SleepWindow,
    val decision: WindowDecision,
    val proposedBedTime: String,
    val proposedWakeTime: String,
    val proposedDuration: String,
    val weekEfficiency: String?,
    val change: WindowChange,
)

data class WeekState(
    val restriction: Boolean,
    val report: WeeklyReport?,
    val window: SleepWindow?,
    val bedTime: String?,
    val wakeTime: String?,
    val bars: List<WeekBar>,
    val chartDescription: String,
    /** Bilan avant/après, à partir de la semaine 6 du programme. */
    val outcome: List<OutcomeRow> = emptyList(),
    /** Rappel de l'avertissement somnolence : première fenêtre et trois premiers bilans hebdomadaires. */
    val showDrowsinessReminder: Boolean = false,
    /** Ajustement hebdomadaire en attente de validation manuelle explicite. */
    val pendingProposal: WindowProposalUi? = null,
    /** Les 7 dernières nuits motivant l'observation et la recommandation. */
    val motivatingNights: List<MotivatingNightUi> = emptyList(),
    /** Analyse locale et facteurs corrélés (k/n, à partir de 14 nuits). */
    val insights: SleepInsightsUi? = null,
)

class WeekViewModel(private val repository: SommelleRepository) : ViewModel() {

    private val planner = ProgramPlanner()
    private val engine = ProgramEngine()
    private val analyzer = SleepInsightsAnalyzer()

    val state: StateFlow<WeekState?> = combine(repository.snapshot.filterNotNull(), repository.daytimeImpacts) { snapshot, impacts ->
        val window = snapshot.windows.maxByOrNull { it.window.effectiveFrom }?.window
        val periods = ProgramHistory.periods(snapshot.program.startDate, snapshot.windows, snapshot.entries)
        val bars = WeekChart.bars(periods)
        val today = repository.today()
        val week = planner.programWeek(snapshot.program.startDate, today) ?: 0
        val outcome = if (week >= ProgramOutcome.AVAILABLE_FROM_WEEK) {
            ProgramOutcome.compare(periods.first(), ProgramOutcome.recentPeriod(snapshot.entries, today), impacts.firstOrNull(), impacts.lastOrNull())
        } else {
            emptyList()
        }
        val texts = Texts.current()
        val step = engine.windowStep(
            today = today,
            startDate = snapshot.program.startDate,
            screening = snapshot.program.screening,
            entries = snapshot.entries,
            windows = snapshot.windows.map { it.window },
            wakeTime = snapshot.program.wakeTime,
            sleepinessChecks = snapshot.sleepinessChecks,
        )
        val pendingProposal = (step as? WindowStep.NewWeeklyDecision)?.let { pending ->
            WindowProposalUi(
                previous = pending.previous,
                decision = pending.decision,
                proposedBedTime = texts.time(pending.decision.window.bedTime),
                proposedWakeTime = texts.time(pending.decision.window.wakeTime),
                proposedDuration = texts.duration(pending.decision.window.duration),
                weekEfficiency = pending.decision.week?.let { texts.percent(it.sleepEfficiency) },
                change = pending.decision.change,
            )
        }
        val insightReport = analyzer.analyze(snapshot.entries)
        val motivatingNights = insightReport.motivatingNights
            .sortedByDescending { it.nightOf }
            .map { entry ->
                val metrics = NightMetrics.of(entry)
                MotivatingNightUi(
                    dateLabel = texts.shortNight(entry.nightOf),
                    timeInBed = texts.duration(metrics.timeInBed),
                    totalSleep = texts.duration(metrics.totalSleepTime),
                    efficiency = texts.percent(metrics.sleepEfficiency),
                )
            }
        val insights = SleepInsightsUi(
            analyzedNights = insightReport.analyzedNights,
            hasEnoughDataForFactors = insightReport.hasEnoughDataForFactors,
            trend = insightReport.efficiencyTrend,
            smoothedEfficiency = insightReport.smoothedEfficiency?.let(texts::percent),
            factors = insightReport.factors.map { f ->
                FactorUi(
                    type = f.type,
                    affectedNights = f.affectedNights,
                    exposedNights = f.exposedNights,
                )
            },
        )
        WeekState(
            restriction = snapshot.program.screening.restrictionAllowed,
            report = ProgramHistory.latestReport(snapshot.windows, snapshot.entries),
            window = window,
            bedTime = window?.let { texts.time(it.bedTime) },
            wakeTime = window?.let { texts.time(it.wakeTime) },
            bars = bars,
            chartDescription = WeekChart.accessibilityDescription(bars),
            outcome = outcome,
            showDrowsinessReminder = snapshot.program.screening.restrictionAllowed &&
                snapshot.windows.size in 1..(DROWSINESS_REMINDER_REVIEWS + 1),
            pendingProposal = pendingProposal,
            motivatingNights = motivatingNights,
            insights = insights,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun confirmProposal(proposal: WindowProposalUi) {
        viewModelScope.launch {
            repository.confirmWeeklyWindow(proposal.decision)
        }
    }

    fun keepCurrentWindow(proposal: WindowProposalUi) {
        viewModelScope.launch {
            repository.keepCurrentWindowForWeek(proposal.previous, proposal.decision.window.effectiveFrom)
        }
    }

    private companion object {
        /** Nombre de bilans hebdomadaires qui rappellent l'avertissement sur la somnolence. */
        const val DROWSINESS_REMINDER_REVIEWS = 3
    }
}
