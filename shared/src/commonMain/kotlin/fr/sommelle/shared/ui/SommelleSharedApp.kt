package fr.sommelle.shared.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import fr.sommelle.core.data.SommelleRepository
import fr.sommelle.core.presentation.ClinicianReport
import fr.sommelle.core.presentation.ProgramEngine
import fr.sommelle.core.presentation.ReminderSettings
import fr.sommelle.core.presentation.ThoughtRecord
import fr.sommelle.core.presentation.WindowStep
import fr.sommelle.shared.SleepReportPdfExporter
import fr.sommelle.shared.SommellePlatform
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

private sealed interface SharedRoute {
    data object Home : SharedRoute
    data object Week : SharedRoute
    data object Exercises : SharedRoute
    data object Settings : SharedRoute
    data class Diary(val nightOf: LocalDate) : SharedRoute
    data object WakeTime : SharedRoute
    data object Night : SharedRoute
    data object Export : SharedRoute
}

@Composable
fun SommelleSharedApp(
    repository: SommelleRepository,
    platform: SommellePlatform,
    pdfExporter: SleepReportPdfExporter,
    appVersion: String = "?",
) {
    val strings = SharedStrings.current()
    val systemDark = isSystemInDarkTheme()
    var darkTheme by remember { mutableStateOf(systemDark) }
    var route by remember { mutableStateOf<SharedRoute>(SharedRoute.Home) }
    var thoughtRecords by remember { mutableStateOf<List<ThoughtRecord>>(emptyList()) }
    val scope = rememberCoroutineScope()
    val engine = remember { ProgramEngine() }

    val snapshot by repository.snapshot.collectAsState(initial = null)
    val reminders by repository.reminderSettings.collectAsState(initial = ReminderSettings())
    val impacts by repository.daytimeImpacts.collectAsState(initial = emptyList())

    LaunchedEffect(snapshot?.program?.startDate) {
        if (snapshot != null) {
            repository.synchronize(autoApplyWeekly = false)
        }
    }

    SommelleSharedTheme(darkTheme = darkTheme || route is SharedRoute.Night) {
        val currentSnapshot = snapshot
        if (currentSnapshot == null) {
            SharedOnboardingScreen(
                strings = strings,
                evaluate = repository::evaluate,
                onConfirm = { answers -> scope.launch { repository.startProgram(answers) } },
            )
            return@SommelleSharedTheme
        }

        val today = repository.today()
        val step = engine.windowStep(
            today = today,
            startDate = currentSnapshot.program.startDate,
            screening = currentSnapshot.program.screening,
            entries = currentSnapshot.entries,
            windows = currentSnapshot.windows.map { it.window },
            wakeTime = currentSnapshot.program.wakeTime,
            sleepinessChecks = currentSnapshot.sleepinessChecks,
        )
        val showTabs = route is SharedRoute.Home || route is SharedRoute.Week || route is SharedRoute.Exercises || route is SharedRoute.Settings

        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f)) {
                when (val r = route) {
                    SharedRoute.Home -> SharedHomeScreen(
                        strings = strings,
                        snapshot = currentSnapshot,
                        today = today,
                        step = step,
                        onOpenDiary = { route = SharedRoute.Diary(it) },
                        onOpenWakeTime = { route = SharedRoute.WakeTime },
                        onOpenWeek = { route = SharedRoute.Week },
                        onOpenNight = { route = SharedRoute.Night },
                        onAnswerSleepiness = { date, reported ->
                            scope.launch { repository.answerSleepinessCheck(date, reported, autoApplyWeekly = false) }
                        },
                    )
                    SharedRoute.Week -> SharedWeekScreen(
                        strings = strings,
                        snapshot = currentSnapshot,
                        pendingProposal = step as? WindowStep.NewWeeklyDecision,
                        onConfirmProposal = { decision -> scope.launch { repository.confirmWeeklyWindow(decision) } },
                        onKeepWindow = { prev, from -> scope.launch { repository.keepCurrentWindowForWeek(prev, from) } },
                        onOpenReport = { route = SharedRoute.Export },
                    )
                    SharedRoute.Exercises -> SharedCognitiveScreen(
                        strings = strings,
                        platform = platform,
                        today = today,
                        records = thoughtRecords,
                        onAddRecord = { thoughtRecords = listOf(it) + thoughtRecords },
                        onClearRecords = { thoughtRecords = emptyList() },
                    )
                    SharedRoute.Settings -> SharedSettingsScreen(
                        strings = strings,
                        appVersion = appVersion,
                        darkTheme = darkTheme,
                        onDarkThemeChange = { darkTheme = it },
                        reminders = reminders,
                        onRemindersChange = { next ->
                            scope.launch {
                                repository.saveReminderSettings(next)
                                if (next.morningEnabled || next.eveningEnabled) {
                                    platform.scheduleDailyReminder(
                                        hour = next.morningTime?.hour ?: 8,
                                        minute = next.morningTime?.minute ?: 0,
                                        title = strings.settingsReminders,
                                        body = strings.fillNight,
                                    )
                                } else {
                                    platform.cancelReminders()
                                }
                            }
                        },
                        onEraseAll = {
                            scope.launch {
                                thoughtRecords = emptyList()
                                platform.cancelReminders()
                                repository.eraseEverything()
                                route = SharedRoute.Home
                            }
                        },
                    )
                    is SharedRoute.Diary -> SharedDiaryScreen(
                        strings = strings,
                        nightOf = r.nightOf,
                        existing = currentSnapshot.entries.firstOrNull { it.nightOf == r.nightOf },
                        onSave = { entry ->
                            scope.launch {
                                repository.saveEntry(entry)
                                repository.synchronize(autoApplyWeekly = false)
                                route = SharedRoute.Home
                            }
                        },
                        onBack = { route = SharedRoute.Home },
                    )
                    SharedRoute.WakeTime -> SharedWakeTimeScreen(
                        strings = strings,
                        initialWake = currentSnapshot.program.wakeTime,
                        onConfirm = { wake ->
                            scope.launch {
                                repository.setWakeTime(wake)
                                repository.synchronize(autoApplyWeekly = false)
                                route = SharedRoute.Home
                            }
                        },
                        onBack = { route = SharedRoute.Home },
                    )
                    SharedRoute.Night -> SharedNightScreen(strings = strings, onClose = { route = SharedRoute.Home })
                    SharedRoute.Export -> SharedExportScreen(
                        strings = strings,
                        report = ClinicianReport.build(
                            today = today,
                            startDate = currentSnapshot.program.startDate,
                            screening = currentSnapshot.program.screening,
                            entries = currentSnapshot.entries,
                            windows = currentSnapshot.windows,
                            impacts = impacts,
                        ),
                        pdfExporter = pdfExporter,
                        onBack = { route = SharedRoute.Week },
                    )
                }
            }
            if (showTabs) {
                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 0.dp, tonalElevation = 0.dp) {
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        listOf(
                            SharedRoute.Home to strings.navHome,
                            SharedRoute.Week to strings.navWeek,
                            SharedRoute.Exercises to strings.navExercises,
                            SharedRoute.Settings to strings.navSettings,
                        ).forEach { (target, label) ->
                            val selected = route == target
                            TextButton(
                                shape = MaterialTheme.shapes.small,
                                onClick = { route = target },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            ) {
                                Text(
                                    label,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
