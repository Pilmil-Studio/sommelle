package fr.sommelle.shared.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import fr.sommelle.core.data.ProgramSnapshot
import fr.sommelle.core.model.AgeBand
import fr.sommelle.core.model.Pathway
import fr.sommelle.core.model.ScreeningAnswers
import fr.sommelle.core.model.ScreeningResult
import fr.sommelle.core.presentation.ProgramPhase
import fr.sommelle.core.presentation.ScreeningFlow
import fr.sommelle.core.presentation.ScreeningQuestion
import fr.sommelle.core.presentation.Texts
import fr.sommelle.core.presentation.WindowStep
import fr.sommelle.core.presentation.nightsToFill
import fr.sommelle.core.presentation.programPhase
import fr.sommelle.core.protocol.ProgramPlanner
import kotlinx.datetime.LocalDate
import kotlin.time.Duration.Companion.minutes

@Composable
fun SharedOnboardingScreen(
    strings: SharedStrings,
    evaluate: (ScreeningAnswers) -> ScreeningResult,
    onConfirm: (ScreeningAnswers) -> Unit,
) {
    var started by remember { mutableStateOf(false) }
    var flow by remember { mutableStateOf(ScreeningFlow()) }
    val texts = Texts.current()

    if (!started) {
        SharedScaffold(
            bottom = { SharedButton(strings.welcomeStart, { started = true }) },
        ) {
            Text(strings.welcomeTitle, style = MaterialTheme.typography.headlineLarge)
            Text(strings.welcomeBody, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }

    val answers = flow.answers
    if (flow.finished && answers != null) {
        val result = evaluate(answers)
        val title = when (result.pathway) {
            Pathway.FULL -> strings.resultFullTitle
            Pathway.WITHOUT_RESTRICTION -> strings.resultPartialTitle
            Pathway.OUT_OF_SCOPE -> strings.resultOutTitle
        }
        SharedScaffold(
            bottom = {
                SharedButton(
                    if (result.pathway == Pathway.OUT_OF_SCOPE) strings.understood else strings.startProgram,
                    { onConfirm(answers) },
                )
                SharedButton(strings.back, { flow = flow.back() }, kind = SharedButtonKind.Quiet)
            },
        ) {
            Text(title, style = MaterialTheme.typography.headlineMedium)
            Text(strings.resultBody, style = MaterialTheme.typography.bodyLarge)
            result.referrals.forEach { Text(texts.referral(it), style = MaterialTheme.typography.bodySmall) }
            result.notices.forEach { Text(texts.notice(it), style = MaterialTheme.typography.bodySmall) }
        }
        return
    }

    if (flow.isAgeStep) {
        SharedScaffold(
            bottom = { SharedButton(strings.back, { started = false }, kind = SharedButtonKind.Quiet) },
        ) {
            Text(strings.ageTitle, style = MaterialTheme.typography.headlineMedium)
            SharedChoiceList(
                options = AgeBand.entries,
                selected = flow.answers?.ageBand,
                label = texts::age,
                onSelect = { flow = flow.chooseAge(it) },
            )
        }
        return
    }

    if (flow.isMedicalStep) {
        var selectedMedical by remember(flow.current) { mutableStateOf(flow.medicalSelection) }
        SharedScaffold(
            bottom = {
                SharedButton(
                    if (selectedMedical.isEmpty()) strings.medicalNone else strings.next,
                    { flow = flow.answerMedical(selectedMedical) },
                )
                SharedButton(strings.back, { flow = flow.back() }, kind = SharedButtonKind.Quiet)
            },
        ) {
            Text(strings.medicalTitle, style = MaterialTheme.typography.headlineMedium)
            Text(strings.medicalHint, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ScreeningQuestion.MEDICAL_GROUP.forEach { question ->
                    val checked = question in selectedMedical
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = if (checked) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
                        shadowElevation = 0.dp,
                        tonalElevation = 0.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .toggleable(value = checked, role = Role.Checkbox) { next ->
                                selectedMedical = if (next) selectedMedical + question else selectedMedical - question
                            },
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Checkbox(checked = checked, onCheckedChange = null)
                            Text(
                                strings.screeningQuestion(question),
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (checked) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
        return
    }

    val currentQuestion = flow.current
    if (currentQuestion != null) {
        SharedScaffold(
            bottom = {
                SharedButton(strings.yes, { flow = flow.answer(true) }, kind = SharedButtonKind.Outlined)
                SharedButton(strings.no, { flow = flow.answer(false) }, kind = SharedButtonKind.Outlined)
                if (currentQuestion.allowsUnsure) {
                    SharedButton(strings.unsure, { flow = flow.answerUnsure() }, kind = SharedButtonKind.Outlined)
                }
                SharedButton(strings.back, { flow = flow.back() }, kind = SharedButtonKind.Quiet)
            },
        ) {
            Text(strings.screeningQuestion(currentQuestion), style = MaterialTheme.typography.headlineMedium)
        }
    }
}

@Composable
fun SharedHomeScreen(
    strings: SharedStrings,
    snapshot: ProgramSnapshot,
    today: LocalDate,
    step: WindowStep?,
    onOpenDiary: (LocalDate) -> Unit,
    onOpenWakeTime: () -> Unit,
    onOpenWeek: () -> Unit,
    onOpenNight: () -> Unit,
    onAnswerSleepiness: (LocalDate, Boolean) -> Unit,
) {
    val texts = Texts.current()
    val planner = remember { ProgramPlanner() }
    val week = planner.programWeek(snapshot.program.startDate, today)
    val (phase, num) = programPhase(week)
    val phaseLabel = when (phase) {
        ProgramPhase.OBSERVATION -> strings.phaseObservation
        ProgramPhase.PROGRAM_WEEK -> strings.phaseWeek(num)
        ProgramPhase.MAINTENANCE -> strings.phaseMaintenance
    }
    val toFill = nightsToFill(today, snapshot.entries.map { it.nightOf }.toSet())
    val diaryAvailable = snapshot.program.screening.pathway != Pathway.OUT_OF_SCOPE

    SharedScaffold(
        bottom = {
            if (diaryAvailable) {
                SharedButton(strings.cantSleep, onOpenNight, kind = SharedButtonKind.Outlined)
            }
        },
    ) {
        SharedSectionLabel(texts.longDate(today))
        SharedSectionLabel(phaseLabel)
        Text(strings.homeHello, style = MaterialTheme.typography.headlineLarge)

        if (step is WindowStep.AwaitingSleepinessCheck) {
            SharedFlatSection(label = strings.phaseWeek(num)) {
                Text(strings.proposalManual, style = MaterialTheme.typography.bodyMedium)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SharedButton(strings.yes, { onAnswerSleepiness(step.reviewDate, true) }, kind = SharedButtonKind.Outlined, modifier = Modifier.weight(1f))
                    SharedButton(strings.no, { onAnswerSleepiness(step.reviewDate, false) }, kind = SharedButtonKind.Outlined, modifier = Modifier.weight(1f))
                }
            }
        }

        if (step is WindowStep.NewWeeklyDecision) {
            SharedFlatSection(label = strings.proposalTitle) {
                Text(strings.proposalManual, style = MaterialTheme.typography.bodyMedium)
                SharedButton(strings.open, onOpenWeek)
            }
        }

        when (step) {
            is WindowStep.Current -> {
                val w = step.window
                val bed = texts.time(w.bedTime)
                val wake = texts.time(w.wakeTime)
                val durMin = w.duration.inWholeMinutes.toInt()
                SharedFlatSection(label = strings.windowTitle) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        SharedSleepWindowDialCanvas(
                            startMinuteOfDay = w.bedTime.hour * 60 + w.bedTime.minute,
                            durationMinutes = durMin,
                            description = "${strings.windowTitle}: $bed - $wake (${texts.duration(durMin.minutes)})",
                        )
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(texts.duration(durMin.minutes), style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.primary)
                            Text("${strings.bedtime}: $bed", style = MaterialTheme.typography.labelMedium)
                            Text("${strings.waketime}: $wake", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
            is WindowStep.NeedsWakeTime -> {
                SharedFlatSection(label = strings.wakeTimeTitle) {
                    SharedButton(strings.open, onOpenWakeTime)
                }
            }
            else -> {
                SharedFlatSection(label = strings.phaseObservation) {
                    Text(strings.resultBody, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        if (diaryAvailable) {
            val haptics = LocalHapticFeedback.current
            val targetDate = toFill.firstOrNull() ?: today
            SharedButton(strings.fillNight, { onOpenDiary(targetDate) })
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (offset in 6 downTo 0) {
                    val date = LocalDate.fromEpochDays(today.toEpochDays() - offset)
                    val filled = snapshot.entries.any { it.nightOf == date }
                    Surface(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpenDiary(date)
                        },
                        shape = RoundedCornerShape(4.dp),
                        color = if (filled) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (filled) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.outlineVariant),
                        shadowElevation = 0.dp,
                        tonalElevation = 0.dp,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(4.dp),
                        ) {
                            Text(date.dayOfMonth.toString(), style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}
