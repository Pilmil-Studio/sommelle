package fr.sommelle.screenshots

import fr.sommelle.core.model.ofMinutes
import androidx.compose.runtime.Composable
import fr.sommelle.core.model.AgeBand
import fr.sommelle.core.model.DiaryEntry
import fr.sommelle.core.model.Pathway
import fr.sommelle.core.model.ScreeningAnswers
import fr.sommelle.core.model.SleepQuality
import fr.sommelle.core.model.SleepWindow
import fr.sommelle.core.model.atTime
import fr.sommelle.core.model.minusDays
import fr.sommelle.core.model.minusHours
import fr.sommelle.core.model.minusMinutes
import fr.sommelle.core.model.of
import fr.sommelle.core.model.plusDays
import fr.sommelle.core.presentation.ClinicianReport
import fr.sommelle.core.presentation.CognitiveDistortion
import fr.sommelle.core.presentation.CognitiveModule
import fr.sommelle.core.presentation.DaytimeImpact
import fr.sommelle.core.presentation.DiaryDraft
import fr.sommelle.core.presentation.DiaryStep
import fr.sommelle.core.presentation.NightTool
import fr.sommelle.core.presentation.ProgramOutcome
import fr.sommelle.core.presentation.ProgramPhase
import fr.sommelle.core.presentation.RecentNightUi
import fr.sommelle.core.presentation.ReminderSettings
import fr.sommelle.core.presentation.ReportTone
import fr.sommelle.core.presentation.ScreeningFlow
import fr.sommelle.core.presentation.StoredWindow
import fr.sommelle.core.presentation.Texts
import fr.sommelle.core.presentation.ThoughtRecord
import fr.sommelle.core.presentation.TimeField
import fr.sommelle.core.presentation.WeekChart
import fr.sommelle.core.presentation.WeeklyReport
import fr.sommelle.core.presentation.WindowStep
import fr.sommelle.core.presentation.recentNights
import fr.sommelle.core.protocol.EfficiencyTrend
import fr.sommelle.core.protocol.PeriodSummary
import fr.sommelle.core.protocol.ProtocolConfig
import fr.sommelle.core.protocol.ScreeningEvaluator
import fr.sommelle.core.protocol.SleepFactorType
import fr.sommelle.core.protocol.WindowChange
import fr.sommelle.core.protocol.WindowDecision
import fr.sommelle.feature.cognitive.ModuleContent
import fr.sommelle.feature.cognitive.ModulesContent
import fr.sommelle.feature.cognitive.ModulesState
import fr.sommelle.feature.cognitive.ThoughtReframingContent
import fr.sommelle.feature.diary.DiaryActions
import fr.sommelle.feature.diary.DiaryContent
import fr.sommelle.feature.diary.DiaryMode
import fr.sommelle.feature.diary.DiaryState
import fr.sommelle.feature.export.ExportContent
import fr.sommelle.feature.home.HomeContent
import fr.sommelle.feature.home.HomeState
import fr.sommelle.feature.home.WakeTimeContent
import fr.sommelle.feature.night.NightContent
import fr.sommelle.feature.onboarding.OnboardingContent
import fr.sommelle.feature.onboarding.OnboardingState
import fr.sommelle.feature.settings.SettingsContent
import fr.sommelle.feature.settings.SettingsState
import fr.sommelle.feature.week.FactorUi
import fr.sommelle.feature.week.MotivatingNightUi
import fr.sommelle.feature.week.SleepInsightsUi
import fr.sommelle.feature.week.WeekContent
import fr.sommelle.feature.week.WeekState
import fr.sommelle.feature.week.WindowProposalUi
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlin.time.Duration

/** Écrans remplis de données d'exemple fabriquées, partagés par les captures de documentation et des stores. */
object Samples {

    private val tuesday = LocalDate.of(2026, 11, 3)
    private val window = SleepWindow(LocalTime.of(0, 30), LocalTime.of(6, 45), Duration.ofMinutes(375), tuesday, ProtocolConfig.DEFAULT.version)

    @Composable
    fun Welcome() = onboarding(OnboardingState.Welcome)

    @Composable
    fun Question() =
        onboarding(OnboardingState.Questions(ScreeningFlow().chooseAge(AgeBand.FROM_45_TO_64).answer(false).answer(false).answer(false)))

    @Composable
    fun Result() {
        val answers = ScreeningAnswers(ageBand = AgeBand.FROM_45_TO_64, safetyCriticalActivity = true)
        onboarding(OnboardingState.Result(ScreeningFlow(), answers, ScreeningEvaluator().evaluate(answers)))
    }

    @Composable
    fun Home() = home(WindowStep.Current(window), ProgramPhase.PROGRAM_WEEK, 2)

    @Composable
    fun HomeObservation() = home(WindowStep.Baseline(daysLeft = 4, loggedNights = 3), ProgramPhase.OBSERVATION, 0)

    @Composable
    fun WakeTime() = WakeTimeContent(LocalTime.of(6, 45), suggested = true, onMinus = {}, onPlus = {}, onConfirm = {}, onBack = {})

    @Composable
    fun Diary(mode: DiaryMode, step: DiaryStep) {
        val previous = DiaryDraft.prefilled(tuesday.minusDays(1), null)
            .withTime(TimeField.BED_TIME, LocalTime.of(23, 15))
            .withTime(TimeField.LIGHTS_OUT, LocalTime.of(23, 30))
            .withAwakeningCount(2)
            .withAwakeMinutes(45)
            .withTime(TimeField.FINAL_WAKE, LocalTime.of(6, 30))
            .withQuality(SleepQuality.FAIR)
            .toEntry()
        DiaryContent(DiaryState(draft = DiaryDraft.prefilled(tuesday, previous), mode = mode, step = step), NoActions, onClose = {})
    }

    @Composable
    fun Week() {
        val bars = WeekChart.bars(listOf(period(510, 350), period(375, 315), period(375, 330)))
        val texts = Texts.current()
        val bed = texts.time(LocalTime.of(0, 15))
        val wake = texts.time(LocalTime.of(6, 45))
        val nextWindow = window.copy(bedTime = LocalTime.of(0, 15), duration = Duration.ofMinutes(390))
        val proposal = WindowProposalUi(
            previous = window,
            decision = WindowDecision(nextWindow, WindowChange.INCREASED, period(375, 330)),
            proposedBedTime = bed,
            proposedWakeTime = wake,
            proposedDuration = texts.duration(nextWindow.duration),
            weekEfficiency = texts.percent(0.88),
            change = WindowChange.INCREASED,
        )
        val motivating = (0L until 7L).map { i ->
            MotivatingNightUi(
                dateLabel = texts.shortNight(tuesday.minusDays(i)),
                timeInBed = texts.duration(Duration.ofMinutes(375)),
                totalSleep = texts.duration(Duration.ofMinutes(330 - (i % 2) * 15)),
                efficiency = texts.percent(if (i % 2 == 0L) 0.88 else 0.84),
            )
        }
        WeekContent(
            WeekState(
                restriction = true,
                report = WeeklyReport(
                    tone = ReportTone.LONGER,
                    efficiency = texts.percent(0.88),
                    change = texts.durationInWords(Duration.ofMinutes(15)),
                    bedTime = bed,
                    wakeTime = wake,
                    loggedNights = 7,
                    requiredNights = 5,
                ),
                window = window,
                bedTime = bed,
                wakeTime = wake,
                bars = bars,
                chartDescription = WeekChart.accessibilityDescription(bars),
                pendingProposal = proposal,
                motivatingNights = motivating,
                insights = SleepInsightsUi(
                    analyzedNights = 21,
                    hasEnoughDataForFactors = true,
                    trend = EfficiencyTrend.IMPROVING,
                    smoothedEfficiency = texts.percent(0.87),
                    factors = listOf(
                        FactorUi(SleepFactorType.WAKE_VARIABILITY, affectedNights = 4, exposedNights = 5),
                        FactorUi(SleepFactorType.PRE_SLEEP_AWAKE_IN_BED, affectedNights = 3, exposedNights = 4),
                    ),
                ),
            ),
        )
    }

    @Composable
    fun Night() = NightContent(selectedTool = NightTool.STIMULUS_CONTROL)

    @Composable
    fun NightBreathing() = NightContent(selectedTool = NightTool.BREATHING)

    @Composable
    fun NightShuffle() = NightContent(selectedTool = NightTool.COGNITIVE_SHUFFLE, shuffleWordIndex = 0, shuffleLetterIndex = 2)

    @Composable
    fun HomeWithQuestion() = HomeContent(
        s = HomeState(
            date = Texts.current().longDate(tuesday),
            phase = ProgramPhase.OBSERVATION,
            week = 0,
            pathway = Pathway.FULL,
            step = WindowStep.Baseline(daysLeft = 7, loggedNights = 0),
            nightsToFill = listOf(tuesday),
            lastNight = tuesday,
            askDaytimeImpact = true,
            recentNights = sampleRecentNights(0),
        ),
        onFillNight = {},
        onChooseWakeTime = {},
        onCantSleep = {},
    )

    @Composable
    fun WeekWithOutcome() {
        val bars = WeekChart.bars(listOf(period(510, 350), period(375, 315), period(390, 360)))
        WeekContent(
            WeekState(
                restriction = true,
                report = WeeklyReport(ReportTone.STEADY, Texts.current().percent(0.9), null, Texts.current().time(LocalTime.of(0, 0)), Texts.current().time(LocalTime.of(6, 45)), 7, 5),
                window = window,
                bedTime = Texts.current().time(LocalTime.of(0, 0)),
                wakeTime = Texts.current().time(LocalTime.of(6, 45)),
                bars = bars,
                chartDescription = WeekChart.accessibilityDescription(bars),
                outcome = ProgramOutcome.compare(
                    period(510, 350).copy(meanSleepOnsetLatency = Duration.ofMinutes(55), meanQualityScore = 2.0),
                    period(405, 370).copy(meanSleepOnsetLatency = Duration.ofMinutes(15), meanWakeAfterSleepOnset = Duration.ofMinutes(20), meanQualityScore = 3.6),
                    DaytimeImpact(tuesday, 3),
                    DaytimeImpact(tuesday.plusDays(42), 1),
                ),
            ),
        )
    }

    @Composable
    fun Settings() = SettingsContent(
        state = SettingsState(
            reminders = ReminderSettings(morningEnabled = true, eveningEnabled = true),
            morningTime = LocalTime.of(7, 15),
            hasWindow = true,
        ),
        notificationsAllowed = true,
        onMorning = {},
        onMorningShift = {},
        onEvening = {},
        onOpenReport = {},
        onErase = {},
    )

    @Composable
    fun Report(showCsvWarning: Boolean = false) {
        val start = tuesday.minusDays(20)
        val entries = (0L until 21L).map { i ->
            val night = start.plusDays(i)
            val inBed = if (i < 7) 510L else 375L
            val asleep = if (i < 7) 350L else 330L
            val out = night.atTime(LocalTime.of(6, 45))
            DiaryEntry(
                nightOf = night,
                bedTime = out.minusMinutes(inBed),
                lightsOutTime = out.minusMinutes(inBed),
                sleepOnsetLatency = Duration.ofMinutes(inBed - asleep),
                awakeningCount = 0,
                wakeAfterSleepOnset = Duration.ZERO,
                finalWakeTime = out,
                outOfBedTime = out,
                quality = SleepQuality.FAIR,
            )
        }
        val windows = listOf(
            StoredWindow(SleepWindow(LocalTime.of(0, 30), LocalTime.of(6, 45), Duration.ofMinutes(375), start.plusDays(7), 2), null),
            StoredWindow(SleepWindow(LocalTime.of(0, 30), LocalTime.of(6, 45), Duration.ofMinutes(375), start.plusDays(14), 2), WindowChange.UNCHANGED_IN_TARGET_RANGE),
        )
        val answers = ScreeningAnswers(ageBand = AgeBand.FROM_45_TO_64)
        ExportContent(
            report = ClinicianReport.build(tuesday, start, ScreeningEvaluator().evaluate(answers), entries, windows, emptyList()),
            onBack = {},
            onSharePdf = {},
            onShareCsv = {},
            initialShowCsvWarning = showCsvWarning,
        )
    }

    @Composable
    fun Exercises() = ModulesContent(
        ModulesState(
            inProgram = true,
            available = CognitiveModule.available(3),
            completed = setOf(CognitiveModule.BELIEFS),
            nextLocked = CognitiveModule.nextLocked(3),
        ),
        onOpen = {},
        onOpenReframe = {},
    )

    @Composable
    fun Exercise() = ModuleContent(CognitiveModule.WIND_DOWN, done = false, onBack = {}, onFinish = {})

    @Composable
    fun ThoughtReframing() = ThoughtReframingContent(
        records = listOf(
            ThoughtRecord(
                id = "s-1",
                createdOn = tuesday.minusDays(1),
                automaticThought = "Si je dors mal, ma journée sera perdue.",
                distortion = CognitiveDistortion.CATASTROPHIZING,
                facts = "Après une courte nuit, j'ai assuré mes tâches principales.",
                balancedThought = "La fatigue sera présente, sans empêcher la journée.",
            ),
        ),
        onSave = { _, _, _, _ -> },
        onClearAll = {},
        onBack = {},
    )

    @Composable
    private fun onboarding(state: OnboardingState) =
        OnboardingContent(state, onStart = {}, onChooseAge = {}, onAnswer = {}, onBack = {}, onConfirm = {})

    @Composable
    private fun home(step: WindowStep, phase: ProgramPhase, week: Int) {
        val count = if (step is WindowStep.Baseline) step.loggedNights else 6
        HomeContent(
            s = HomeState(
                date = Texts.current().longDate(tuesday),
                phase = phase,
                week = week,
                pathway = Pathway.FULL,
                step = step,
                nightsToFill = listOf(tuesday),
                lastNight = tuesday,
                recentNights = sampleRecentNights(count),
            ),
            onFillNight = {},
            onChooseWakeTime = {},
            onCantSleep = {},
        )
    }

    private fun sampleRecentNights(loggedCount: Int = 6): List<RecentNightUi> {
        val entries = (1L..loggedCount.toLong()).map { i ->
            val night = tuesday.minusDays(i)
            val out = night.atTime(LocalTime.of(6, 45))
            DiaryEntry(
                nightOf = night,
                bedTime = out.minusHours(7),
                lightsOutTime = out.minusHours(7),
                sleepOnsetLatency = Duration.ofMinutes(15),
                awakeningCount = 1,
                wakeAfterSleepOnset = Duration.ofMinutes(15),
                finalWakeTime = out,
                outOfBedTime = out,
                quality = if (i % 2 == 0L) SleepQuality.GOOD else SleepQuality.FAIR,
            )
        }
        return recentNights(tuesday, entries, listOf(tuesday))
    }

    private fun period(inBed: Long, asleep: Long) = PeriodSummary(
        loggedNights = 7,
        meanTimeInBed = Duration.ofMinutes(inBed),
        meanTotalSleepTime = Duration.ofMinutes(asleep),
        sleepEfficiency = asleep.toDouble() / inBed,
        meanSleepOnsetLatency = Duration.ofMinutes(30),
        meanWakeAfterSleepOnset = Duration.ofMinutes(30),
        meanQualityScore = 3.0,
    )

    private object NoActions : DiaryActions {
        override fun shift(field: TimeField, minutes: Long) = Unit
        override fun setTime(field: TimeField, value: LocalTime) = Unit
        override fun sleepOnset(minutes: Long) = Unit
        override fun awakeningCount(count: Int) = Unit
        override fun awakeMinutes(minutes: Long) = Unit
        override fun quality(value: SleepQuality) = Unit
        override fun next(onSaved: () -> Unit) = Unit
        override fun back(): Boolean = false
        override fun editFromSummary(step: DiaryStep) = Unit
        override fun guidedFromStart() = Unit
        override fun goFaster() = Unit
        override fun dismissIssue() = Unit
        override fun save(onSaved: () -> Unit) = Unit
    }
}
