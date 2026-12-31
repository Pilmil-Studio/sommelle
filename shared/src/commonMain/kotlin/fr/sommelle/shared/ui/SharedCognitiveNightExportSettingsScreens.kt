package fr.sommelle.shared.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import fr.sommelle.core.presentation.BreathPhase
import fr.sommelle.core.presentation.BreathingPacer
import fr.sommelle.core.presentation.ClinicianReport
import fr.sommelle.core.presentation.CognitiveDistortion
import fr.sommelle.core.presentation.CognitiveModule
import fr.sommelle.core.presentation.CognitiveShuffleDeck
import fr.sommelle.core.presentation.NightTool
import fr.sommelle.core.presentation.ReminderSettings
import fr.sommelle.core.presentation.ThoughtRecord
import fr.sommelle.shared.SleepReportLabels
import fr.sommelle.shared.SleepReportPdfExporter
import fr.sommelle.shared.SommellePlatform
import kotlinx.coroutines.delay
import kotlinx.datetime.LocalDate

@Composable
fun SharedCognitiveScreen(
    strings: SharedStrings,
    platform: SommellePlatform,
    today: LocalDate,
    records: List<ThoughtRecord>,
    onAddRecord: (ThoughtRecord) -> Unit,
    onClearRecords: () -> Unit,
) {
    var showReframe by remember { mutableStateOf(false) }
    var speaking by remember { mutableStateOf(false) }

    if (showReframe) {
        var step by remember { mutableIntStateOf(1) }
        var thought by remember { mutableStateOf("") }
        var distortion by remember { mutableStateOf<CognitiveDistortion?>(null) }
        var facts by remember { mutableStateOf("") }
        var balanced by remember { mutableStateOf("") }

        SharedScaffold(
            bottom = {
                if (step < 4) {
                    SharedButton(strings.next, { step++ }, enabled = step != 1 || thought.isNotBlank())
                } else {
                    SharedButton(
                        strings.save,
                        {
                            onAddRecord(
                                ThoughtRecord(
                                    id = "${today}-${records.size + 1}",
                                    createdOn = today,
                                    automaticThought = thought.trim(),
                                    distortion = distortion,
                                    facts = facts.trim(),
                                    balancedThought = balanced.trim(),
                                ),
                            )
                            thought = ""
                            distortion = null
                            facts = ""
                            balanced = ""
                            step = 1
                        },
                        enabled = balanced.isNotBlank(),
                    )
                }
                SharedButton(strings.back, { if (step > 1) step-- else showReframe = false }, kind = SharedButtonKind.Quiet)
            },
        ) {
            Text(strings.reframeTitle, style = MaterialTheme.typography.headlineMedium)
            when (step) {
                1 -> OutlinedTextField(thought, { thought = it }, label = { Text(strings.reframeStep1) }, shape = RoundedCornerShape(4.dp), modifier = Modifier.fillMaxWidth())
                2 -> {
                    SharedSectionLabel(strings.reframeStep2)
                    SharedChoiceList(CognitiveDistortion.entries, distortion, strings::distortionLabel, { distortion = it })
                }
                3 -> OutlinedTextField(facts, { facts = it }, label = { Text(strings.reframeStep3) }, shape = RoundedCornerShape(4.dp), modifier = Modifier.fillMaxWidth())
                else -> OutlinedTextField(balanced, { balanced = it }, label = { Text(strings.reframeStep4) }, shape = RoundedCornerShape(4.dp), modifier = Modifier.fillMaxWidth())
            }
            if (records.isNotEmpty()) {
                SharedFlatSection(label = strings.reframeLabel) {
                    records.forEachIndexed { idx, rec ->
                        if (idx > 0) HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                        Text(rec.automaticThought, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(rec.balancedThought, style = MaterialTheme.typography.bodyMedium)
                    }
                    SharedButton(strings.erase, onClearRecords, kind = SharedButtonKind.Quiet)
                }
            }
        }
        return
    }

    SharedScaffold {
        Text(strings.exercisesTitle, style = MaterialTheme.typography.headlineLarge)
        SharedFlatSection(label = strings.reframeLabel) {
            Text(strings.reframeTitle, style = MaterialTheme.typography.titleMedium)
            SharedButton(strings.open, { showReframe = true }, kind = SharedButtonKind.Outlined)
        }
        CognitiveModule.entries.forEach { module ->
            val title = strings.moduleTitle(module)
            val summary = strings.moduleSummary(module)
            SharedFlatSection(label = title) {
                Text(summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                SharedButton(
                    if (speaking) strings.voiceStop else strings.voiceStart,
                    {
                        if (speaking) {
                            platform.stopSpeaking()
                            speaking = false
                        } else {
                            platform.speak("$title. $summary", strings.languageCode)
                            speaking = true
                        }
                    },
                    kind = SharedButtonKind.Quiet,
                )
            }
        }
    }
}

@Composable
fun SharedNightScreen(strings: SharedStrings, onClose: () -> Unit) {
    var tool by remember { mutableStateOf(NightTool.STIMULUS_CONTROL) }
    var pmrIdx by remember { mutableIntStateOf(0) }
    var wordIdx by remember { mutableIntStateOf(0) }
    var letterIdx by remember { mutableIntStateOf(0) }
    var elapsedMs by remember { mutableLongStateOf(0L) }
    var lastPhase by remember { mutableStateOf(BreathPhase.INHALE) }
    val haptics = LocalHapticFeedback.current

    LaunchedEffect(tool) {
        if (tool != NightTool.BREATHING) return@LaunchedEffect
        while (true) {
            delay(60L)
            elapsedMs = (elapsedMs + 60L) % BreathingPacer.CYCLE_MS
            val phase = BreathingPacer.at(elapsedMs).phase
            if (phase != lastPhase) {
                lastPhase = phase
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SharedColors.DarkBg)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
    ) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Text(strings.nightTitle, style = MaterialTheme.typography.headlineMedium, color = SharedColors.DarkInk)
            val tools = listOf(
                NightTool.STIMULUS_CONTROL to strings.nightToolStimulus,
                NightTool.BREATHING to strings.nightToolBreathing,
                NightTool.PMR to strings.nightToolPmr,
                NightTool.COGNITIVE_SHUFFLE to strings.nightToolShuffle,
            )
            tools.chunked(2).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { (t, label) ->
                        SharedButton(
                            label,
                            { tool = t },
                            kind = if (t == tool) SharedButtonKind.Primary else SharedButtonKind.Outlined,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
            HorizontalDivider(thickness = 1.dp, color = SharedColors.DarkDivider)
            when (tool) {
                NightTool.STIMULUS_CONTROL -> Text(strings.nightStimulusHint, style = MaterialTheme.typography.bodyLarge, color = SharedColors.DarkInkMuted)
                NightTool.BREATHING -> {
                    val state = BreathingPacer.at(elapsedMs)
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Canvas(Modifier.size(160.dp)) {
                            val maxR = size.minDimension / 2f - 8.dp.toPx()
                            drawCircle(color = SharedColors.DarkDivider, radius = maxR, style = Stroke(width = 2.dp.toPx()))
                            drawCircle(color = SharedColors.DarkAccent, radius = maxR * state.radiusFraction, style = Stroke(width = 4.dp.toPx()))
                        }
                        Text(if (state.phase == BreathPhase.INHALE) strings.nightInhale else strings.nightExhale, style = MaterialTheme.typography.headlineSmall, color = SharedColors.DarkInk)
                        Text(strings.nightBreathHint, style = MaterialTheme.typography.bodyMedium, color = SharedColors.DarkInkMuted, textAlign = TextAlign.Center)
                    }
                }
                NightTool.PMR -> {
                    val safe = pmrIdx.coerceIn(0, strings.nightPmrSteps.lastIndex)
                    Text(strings.nightPmrSteps[safe], style = MaterialTheme.typography.bodyLarge, color = SharedColors.DarkInk)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SharedButton(strings.back, { pmrIdx = (safe - 1).coerceAtLeast(0) }, kind = SharedButtonKind.Outlined, enabled = safe > 0, modifier = Modifier.weight(1f))
                        SharedButton(strings.next, { pmrIdx = (safe + 1).coerceAtMost(strings.nightPmrSteps.lastIndex) }, kind = SharedButtonKind.Outlined, enabled = safe < strings.nightPmrSteps.lastIndex, modifier = Modifier.weight(1f))
                    }
                }
                NightTool.COGNITIVE_SHUFFLE -> {
                    val word = CognitiveShuffleDeck.wordAt(wordIdx, strings.languageCode)
                    val letter = CognitiveShuffleDeck.letterAt(wordIdx, letterIdx, strings.languageCode)
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text(strings.nightShuffleHint, style = MaterialTheme.typography.bodyMedium, color = SharedColors.DarkInkMuted, textAlign = TextAlign.Center)
                        Text(word, style = MaterialTheme.typography.labelMedium, color = SharedColors.DarkInkMuted)
                        Surface(shape = RoundedCornerShape(4.dp), color = SharedColors.DarkSurface, border = BorderStroke(1.dp, SharedColors.DarkAccent), shadowElevation = 0.dp, tonalElevation = 0.dp, modifier = Modifier.size(96.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(letter.toString(), style = MaterialTheme.typography.displayLarge.copy(fontFamily = FontFamily.Serif), color = SharedColors.DarkInk)
                            }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            SharedButton(
                                strings.nightNextLetter,
                                {
                                    if (letterIdx + 1 < word.length) {
                                        letterIdx++
                                    } else {
                                        wordIdx++
                                        letterIdx = 0
                                    }
                                },
                                kind = SharedButtonKind.Outlined,
                                modifier = Modifier.weight(1f),
                            )
                            SharedButton(strings.nightNewWord, { wordIdx++; letterIdx = 0 }, kind = SharedButtonKind.Quiet, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
        SharedButton(strings.nightClose, onClose, kind = SharedButtonKind.Outlined)
    }
}

@Composable
fun SharedExportScreen(
    strings: SharedStrings,
    report: ClinicianReport,
    pdfExporter: SleepReportPdfExporter,
    onBack: () -> Unit,
) {
    var status by remember { mutableStateOf<String?>(null) }
    var showCsvWarning by remember { mutableStateOf(false) }

    SharedScaffold(
        bottom = {
            SharedButton(strings.exportPdf, {
                val path = runCatching { pdfExporter.exportPdf(report, SleepReportLabels.forLanguage(strings.languageCode)) }.getOrNull()
                status = path
            })
            SharedButton(strings.exportCsv, { showCsvWarning = true }, kind = SharedButtonKind.Quiet)
            SharedButton(strings.back, onBack, kind = SharedButtonKind.Quiet)
        },
    ) {
        SharedSectionLabel(strings.exportNonDiagnostic)
        Text(strings.exportTitle, style = MaterialTheme.typography.headlineMedium)
        status?.let { Text(it, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary) }
        report.weeks.forEach { w ->
            SharedFlatSection(label = w.label) {
                Text("${w.timeInBed} / ${w.totalSleep} · ${w.efficiency}", style = MaterialTheme.typography.labelMedium)
            }
        }
        if (report.observedFactors.isNotEmpty()) {
            val reportLabels = SleepReportLabels.forLanguage(strings.languageCode)
            SharedFlatSection(label = reportLabels.factorsHeading) {
                report.observedFactors.forEach { factor ->
                    Text(
                        reportLabels.factorLine(factor.type, factor.affectedNights, factor.exposedNights),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }

    if (showCsvWarning) {
        AlertDialog(
            onDismissRequest = { showCsvWarning = false },
            shape = RoundedCornerShape(4.dp),
            tonalElevation = 0.dp,
            title = { Text(strings.exportCsvWarningTitle) },
            text = { Text(strings.exportCsvWarningBody) },
            confirmButton = {
                TextButton(onClick = { showCsvWarning = false }) { Text(strings.share) }
            },
            dismissButton = {
                TextButton(onClick = { showCsvWarning = false }) { Text(strings.cancel) }
            },
        )
    }
}

@Composable
fun SharedSettingsScreen(
    strings: SharedStrings,
    appVersion: String,
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    reminders: ReminderSettings,
    onRemindersChange: (ReminderSettings) -> Unit,
    onEraseAll: () -> Unit,
) {
    var confirmErase by remember { mutableStateOf(false) }
    SharedScaffold {
        Text(strings.settingsTitle, style = MaterialTheme.typography.headlineLarge)

        SharedFlatSection(label = strings.settingsReminders) {
            Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(strings.settingsMorning, style = MaterialTheme.typography.bodyMedium)
                Switch(reminders.morningEnabled, { onRemindersChange(reminders.copy(morningEnabled = it)) })
            }
            Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(strings.settingsEvening, style = MaterialTheme.typography.bodyMedium)
                Switch(reminders.eveningEnabled, { onRemindersChange(reminders.copy(eveningEnabled = it)) })
            }
        }

        SharedFlatSection(label = strings.settingsAppearance) {
            Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(strings.settingsDarkMode, style = MaterialTheme.typography.bodyMedium)
                Switch(darkTheme, onDarkThemeChange)
            }
        }

        SharedFlatSection(label = strings.settingsData) {
            Text(strings.settingsBackupPolicy, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            SharedButton(strings.erase, { confirmErase = true }, kind = SharedButtonKind.Quiet)
        }

        val uriHandler = LocalUriHandler.current
        SharedFlatSection(label = strings.settingsFeedback) {
            Text(strings.settingsFeedbackHint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("contact@pilmil.org", style = MaterialTheme.typography.labelMedium)
            SharedButton(
                strings.write,
                { runCatching { uriHandler.openUri("mailto:contact@pilmil.org?subject=Sommelle") } },
                kind = SharedButtonKind.Outlined,
            )
        }

        Text(strings.settingsVersion(appVersion), style = MaterialTheme.typography.labelMedium)
        Text(strings.settingsNotMedicalDevice, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }

    if (confirmErase) {
        AlertDialog(
            onDismissRequest = { confirmErase = false },
            shape = RoundedCornerShape(4.dp),
            tonalElevation = 0.dp,
            title = { Text(strings.erase) },
            text = { Text(strings.settingsEraseConfirm) },
            confirmButton = {
                TextButton(onClick = {
                    confirmErase = false
                    onEraseAll()
                }) { Text(strings.erase) }
            },
            dismissButton = {
                TextButton(onClick = { confirmErase = false }) { Text(strings.cancel) }
            },
        )
    }
}
