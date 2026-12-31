package fr.sommelle.shared.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import fr.sommelle.core.data.ProgramSnapshot
import fr.sommelle.core.model.DiaryEntry
import fr.sommelle.core.model.SleepQuality
import fr.sommelle.core.model.SleepWindow
import fr.sommelle.core.model.of
import fr.sommelle.core.presentation.DiaryDraft
import fr.sommelle.core.presentation.ProgramHistory
import fr.sommelle.core.presentation.Texts
import fr.sommelle.core.presentation.TimeField
import fr.sommelle.core.presentation.WindowStep
import fr.sommelle.core.protocol.NightMetrics
import fr.sommelle.core.protocol.SleepInsightsAnalyzer
import fr.sommelle.core.protocol.WindowDecision
import fr.sommelle.shared.SleepReportLabels
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

@Composable
fun SharedWakeTimeScreen(
    strings: SharedStrings,
    initialWake: LocalTime?,
    onConfirm: (LocalTime) -> Unit,
    onBack: () -> Unit,
) {
    val texts = Texts.current()
    var minutes by remember { mutableIntStateOf(((initialWake ?: LocalTime.of(7, 0)).toSecondOfDay()) / 60) }
    val current = LocalTime(minutes / 60, minutes % 60)

    SharedScaffold(
        bottom = {
            SharedButton(strings.confirm, { onConfirm(current) })
            SharedButton(strings.back, onBack, kind = SharedButtonKind.Quiet)
        },
    ) {
        Text(strings.wakeTimeTitle, style = MaterialTheme.typography.headlineMedium)
        SharedTimeStepper(
            value = texts.time(current),
            onMinus15 = { minutes = ((minutes - 15) % 1440 + 1440) % 1440 },
            onPlus15 = { minutes = (minutes + 15) % 1440 },
        )
    }
}

@Composable
fun SharedDiaryScreen(
    strings: SharedStrings,
    nightOf: LocalDate,
    existing: DiaryEntry?,
    onSave: (DiaryEntry) -> Unit,
    onBack: () -> Unit,
) {
    val texts = Texts.current()
    var draft by remember(nightOf, existing) {
        mutableStateOf(DiaryDraft.prefilled(nightOf, existing))
    }

    SharedScaffold(
        bottom = {
            SharedButton(strings.save, { onSave(draft.toEntry()) })
            SharedButton(strings.back, onBack, kind = SharedButtonKind.Quiet)
        },
    ) {
        SharedSectionLabel(texts.nightLabel(nightOf))
        Text(strings.diaryTitle, style = MaterialTheme.typography.headlineMedium)

        SharedFlatSection(label = strings.bedtime) {
            SharedTimeStepper(
                value = texts.time(draft.bedTime),
                onMinus15 = { draft = draft.shift(TimeField.BED_TIME, -15) },
                onPlus15 = { draft = draft.shift(TimeField.BED_TIME, 15) },
            )
        }
        SharedFlatSection(label = strings.waketime) {
            SharedTimeStepper(
                value = texts.time(draft.finalWake),
                onMinus15 = {
                    draft = draft.shift(TimeField.FINAL_WAKE, -15).shift(TimeField.OUT_OF_BED, -15)
                },
                onPlus15 = {
                    draft = draft.shift(TimeField.FINAL_WAKE, 15).shift(TimeField.OUT_OF_BED, 15)
                },
            )
        }
        SharedFlatSection(label = strings.diaryQuality) {
            SharedChoiceList(
                options = SleepQuality.entries,
                selected = draft.quality,
                label = { "${it.score} / 5" },
                onSelect = { draft = draft.withQuality(it) },
            )
        }
    }
}

@Composable
fun SharedWeekScreen(
    strings: SharedStrings,
    snapshot: ProgramSnapshot,
    pendingProposal: WindowStep.NewWeeklyDecision?,
    onConfirmProposal: (WindowDecision) -> Unit,
    onKeepWindow: (SleepWindow, LocalDate) -> Unit,
    onOpenReport: () -> Unit,
) {
    val texts = Texts.current()
    val analyzer = remember { SleepInsightsAnalyzer() }
    val insightReport = analyzer.analyze(snapshot.entries)
    val latestWindow = snapshot.windows.maxByOrNull { it.window.effectiveFrom }?.window
    val latestReport = ProgramHistory.latestReport(snapshot.windows, snapshot.entries)

    SharedScaffold {
        SharedSectionLabel(strings.weekTitle)
        Text(
            latestReport?.efficiency ?: texts.percent(insightReport.recentEfficiency ?: 0.0),
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.primary,
        )

        if (latestWindow != null) {
            SharedFlatSection(label = strings.windowTitle) {
                Text(
                    "${texts.time(latestWindow.bedTime)} – ${texts.time(latestWindow.wakeTime)}",
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }

        if (pendingProposal != null) {
            SharedFlatSection(label = strings.proposalTitle) {
                val p = pendingProposal.decision
                Text(
                    "${texts.time(p.window.bedTime)} – ${texts.time(p.window.wakeTime)} (${texts.duration(p.window.duration)})",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(strings.proposalManual, style = MaterialTheme.typography.bodySmall)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SharedButton(strings.confirm, { onConfirmProposal(p) }, modifier = Modifier.weight(1f))
                    SharedButton(
                        strings.keep,
                        { onKeepWindow(pendingProposal.previous, p.window.effectiveFrom) },
                        kind = SharedButtonKind.Outlined,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        if (insightReport.motivatingNights.isNotEmpty()) {
            SharedFlatSection(label = strings.last7Title) {
                insightReport.motivatingNights.sortedByDescending { it.nightOf }.forEachIndexed { idx, entry ->
                    if (idx > 0) HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                    val m = NightMetrics.of(entry)
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(texts.shortNight(entry.nightOf), style = MaterialTheme.typography.labelMedium)
                        Text("${texts.duration(m.totalSleepTime)}/${texts.duration(m.timeInBed)}", style = MaterialTheme.typography.labelMedium)
                        Text(texts.percent(m.sleepEfficiency), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        SharedFlatSection(label = strings.factorsTitle) {
            if (!insightReport.hasEnoughDataForFactors) {
                Text(
                    strings.factorsPending(insightReport.analyzedNights, SleepInsightsAnalyzer.MIN_NIGHTS_FOR_FACTORS),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                val reportLabels = SleepReportLabels.forLanguage(strings.languageCode)
                insightReport.factors.forEach { factor ->
                    Text(
                        reportLabels.factorLine(factor.type, factor.affectedNights, factor.exposedNights),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }

        SharedButton(strings.weekReportButton, onOpenReport, kind = SharedButtonKind.Outlined)
    }
}
