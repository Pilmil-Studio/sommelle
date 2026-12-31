package fr.sommelle.feature.export

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.sommelle.core.data.SommelleRepository
import fr.sommelle.core.designsystem.BackPill
import fr.sommelle.core.designsystem.ComparisonRow
import fr.sommelle.core.designsystem.ComparisonTable
import fr.sommelle.core.designsystem.FlatSection
import fr.sommelle.core.designsystem.InfoLine
import fr.sommelle.core.designsystem.ScreenScaffold
import fr.sommelle.core.designsystem.ScreenTitle
import fr.sommelle.core.designsystem.SectionLabel
import fr.sommelle.core.designsystem.SommelleButton
import fr.sommelle.core.designsystem.SommelleButtonStyle
import fr.sommelle.core.designsystem.SommelleIcons
import fr.sommelle.core.presentation.ClinicianReport
import fr.sommelle.core.presentation.DiaryCsv
import fr.sommelle.core.protocol.SleepFactorType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class ExportState(val report: ClinicianReport, val csv: String)

class ExportViewModel(repository: SommelleRepository) : ViewModel() {
    val state: StateFlow<ExportState?> = combine(repository.snapshot.filterNotNull(), repository.daytimeImpacts) { snapshot, impacts ->
        ExportState(
            report = ClinicianReport.build(
                today = repository.today(),
                startDate = snapshot.program.startDate,
                screening = snapshot.program.screening,
                entries = snapshot.entries,
                windows = snapshot.windows,
                impacts = impacts,
            ),
            csv = DiaryCsv.export(snapshot.entries),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}

@Composable
fun ExportScreen(repository: SommelleRepository, onBack: () -> Unit) {
    val viewModel: ExportViewModel = viewModel { ExportViewModel(repository) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val s = state ?: return
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var failed by remember { mutableStateOf(false) }

    // Une erreur de création ou de partage s'affiche à l'écran, sans fermer l'appli.
    fun export(block: suspend () -> Unit) {
        failed = false
        scope.launch {
            try {
                block()
            } catch (_: Exception) {
                failed = true
            }
        }
    }

    ExportContent(
        report = s.report,
        onBack = onBack,
        onSharePdf = {
            export {
                val file = withContext(Dispatchers.IO) { PdfReport.write(context, s.report) }
                PdfReport.share(context, file, "application/pdf")
            }
        },
        onShareCsv = {
            export {
                val file = withContext(Dispatchers.IO) { PdfReport.writeCsv(context, s.csv) }
                PdfReport.share(context, file, "text/csv")
            }
        },
        hasData = s.report.weeks.isNotEmpty(),
        failed = failed,
    )
}

/** Résumé à l'écran, lisible directement par le médecin sur le téléphone. */
@Composable
fun ExportContent(
    report: ClinicianReport,
    onBack: () -> Unit,
    onSharePdf: () -> Unit,
    onShareCsv: () -> Unit,
    hasData: Boolean = true,
    failed: Boolean = false,
    initialShowCsvWarning: Boolean = false,
) {
    var confirmCsvShare by rememberSaveable { mutableStateOf(initialShowCsvWarning) }
    ScreenScaffold(
        bottom = {
            if (failed) {
                // Zone annoncée par TalkBack dès qu'elle apparaît.
                Text(
                    stringResource(R.string.export_error),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
            if (!hasData) Text(stringResource(R.string.export_nothing), style = MaterialTheme.typography.bodyMedium)
            SommelleButton(stringResource(R.string.export_share_pdf), onSharePdf, enabled = hasData)
            SommelleButton(stringResource(R.string.export_share_csv), { confirmCsvShare = true }, style = SommelleButtonStyle.Quiet, enabled = hasData)
        },
    ) {
        BackPill(onBack)
        SectionLabel(stringResource(R.string.export_non_diagnostic_banner))
        ScreenTitle(stringResource(R.string.export_title))
        Text(stringResource(R.string.export_intro), style = MaterialTheme.typography.bodyMedium)
        InfoLine(SommelleIcons.History, stringResource(R.string.export_share_hint))

        FlatSection(label = stringResource(R.string.export_program)) {
            Line(stringResource(R.string.export_started, report.programStart) + " · " + report.programWeek)
            Line(stringResource(R.string.export_age, report.ageBand))
            Line(stringResource(R.string.export_pathway, report.pathway))
            report.currentWindow?.let { Line(stringResource(R.string.export_window, it)) }
        }

        if (report.safetyNotes.isNotEmpty()) {
            FlatSection(label = stringResource(R.string.export_safety)) {
                report.safetyNotes.forEach { Line("• $it") }
            }
        }

        FlatSection(label = stringResource(R.string.export_weeks)) {
            if (report.weeks.isEmpty()) Line(stringResource(R.string.export_empty))
            report.weeks.forEach { week ->
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("${week.label} · ${stringResource(R.string.export_nights, week.nights)}", style = MaterialTheme.typography.titleSmall)
                    Line(
                        "${stringResource(R.string.export_in_bed)} ${week.timeInBed} · ${stringResource(R.string.export_asleep)} ${week.totalSleep} · " +
                            "${stringResource(R.string.export_efficiency)} ${week.efficiency}",
                    )
                    Line(
                        "${stringResource(R.string.export_onset)} ${week.sleepOnset} · ${stringResource(R.string.export_awake)} ${week.awake} · " +
                            "${stringResource(R.string.export_quality)} ${week.quality}",
                    )
                    Line("${stringResource(R.string.export_window_short)} : ${week.window}")
                }
            }
        }

        if (report.outcome.isNotEmpty()) {
            FlatSection(label = stringResource(R.string.export_outcome)) {
                ComparisonTable(
                    beforeTitle = stringResource(R.string.export_pdf_baseline),
                    afterTitle = stringResource(R.string.export_outcome_today),
                    rows = report.outcome.map { ComparisonRow(it.metric.label, it.before, it.after, it.trend.word) },
                )
            }
        }

        if (report.observedFactors.isNotEmpty()) {
            FlatSection(label = stringResource(R.string.export_factors_title)) {
                report.observedFactors.forEach { factor ->
                    val res = when (factor.type) {
                        SleepFactorType.WAKE_VARIABILITY -> R.string.export_factor_wake_variability
                        SleepFactorType.PRE_SLEEP_AWAKE_IN_BED -> R.string.export_factor_pre_sleep
                        SleepFactorType.MORNING_LINGER_IN_BED -> R.string.export_factor_morning_linger
                    }
                    Line("• " + stringResource(res, factor.affectedNights, factor.exposedNights))
                }
            }
        }

        Text(stringResource(R.string.export_disclaimer), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }

    if (confirmCsvShare) {
        AlertDialog(
            onDismissRequest = { confirmCsvShare = false },
            shape = RoundedCornerShape(4.dp),
            tonalElevation = 0.dp,
            title = { Text(stringResource(R.string.export_csv_warning_title)) },
            text = { Text(stringResource(R.string.export_csv_warning_text), style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                TextButton(shape = RoundedCornerShape(4.dp), onClick = {
                    confirmCsvShare = false
                    onShareCsv()
                }) { Text(stringResource(R.string.export_csv_warning_confirm)) }
            },
            dismissButton = {
                TextButton(shape = RoundedCornerShape(4.dp), onClick = { confirmCsvShare = false }) { Text(stringResource(R.string.export_csv_warning_cancel)) }
            },
        )
    }
}

@Composable
private fun Line(text: String) {
    Text(text, style = MaterialTheme.typography.bodySmall)
}
