package fr.sommelle.feature.week

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.sommelle.core.data.SommelleRepository
import fr.sommelle.core.designsystem.ComparisonRow
import fr.sommelle.core.designsystem.ComparisonTable
import fr.sommelle.core.designsystem.ScreenPlaceholder
import fr.sommelle.core.designsystem.ScreenScaffold
import fr.sommelle.core.designsystem.ScreenTitle
import fr.sommelle.core.designsystem.SommelleButton
import fr.sommelle.core.designsystem.SommelleButtonStyle
import fr.sommelle.core.designsystem.SommelleIcons
import fr.sommelle.core.designsystem.windowCardColors
import fr.sommelle.core.presentation.EfficiencyBand
import fr.sommelle.core.presentation.ReportTone
import fr.sommelle.core.presentation.WeekBar
import fr.sommelle.core.presentation.WeeklyReport
import kotlin.math.roundToInt

@Composable
fun WeekScreen(
    repository: SommelleRepository,
    onOpenReport: () -> Unit = {},
) {
    val viewModel: WeekViewModel = viewModel { WeekViewModel(repository) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val s = state
    if (s == null) {
        ScreenPlaceholder()
        return
    }
    WeekContent(s, onOpenReport)
}

/** Bilan sans état ni dépendance : affiché tel quel dans les captures de la documentation. */
@Composable
fun WeekContent(
    s: WeekState,
    onOpenReport: () -> Unit = {},
) {
    var showHow by rememberSaveable { mutableStateOf(false) }
    var showRelapse by rememberSaveable { mutableStateOf(false) }

    ScreenScaffold {
        Text(stringResource(R.string.week_label), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        val (title, text) = headline(s)
        ScreenTitle(title)
        // Les mots d'abord, le pourcentage ensuite, et une phrase qui dédramatise la variabilité.
        s.report?.takeIf { s.restriction && it.efficiency != null }?.let { r ->
            val summary = when (r.efficiencyBand) {
                EfficiencyBand.HIGH -> R.string.week_summary_high
                EfficiencyBand.MID -> R.string.week_summary_mid
                else -> R.string.week_summary_low
            }
            Text(stringResource(summary, r.efficiency.orEmpty()), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onBackground)
        }
        Text(text, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onBackground)
        if (s.restriction && s.report?.efficiency != null) {
            Text(stringResource(R.string.week_variability), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        if (s.report?.sleepinessReported == true) {
            Text(
                stringResource(R.string.week_sleepiness_doctor),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        if (s.showDrowsinessReminder) {
            Text(
                stringResource(R.string.week_drowsiness_reminder),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (s.bedTime != null && s.wakeTime != null) WindowCard(s.bedTime, s.wakeTime)

        if (s.outcome.isNotEmpty()) {
            Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(stringResource(R.string.week_outcome_title), style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
                    Text(stringResource(R.string.week_outcome_text), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    ComparisonTable(
                        beforeTitle = stringResource(R.string.week_outcome_before),
                        afterTitle = stringResource(R.string.week_outcome_after),
                        rows = s.outcome.map { ComparisonRow(it.metric.label, it.before, it.after, it.trend.word) },
                    )
                }
            }
        }

        Chart(s.bars, s.chartDescription)

        SommelleButton(
            text = stringResource(R.string.week_report_button),
            onClick = onOpenReport,
            style = SommelleButtonStyle.Outlined,
            icon = SommelleIcons.Chart,
        )

        if (s.restriction) {
            SommelleButton(
                text = stringResource(R.string.week_how_title),
                onClick = { showHow = !showHow },
                style = SommelleButtonStyle.Quiet,
            )
            if (showHow) {
                Text(stringResource(R.string.week_how_text), style = MaterialTheme.typography.bodyMedium)
            }
        }

        SommelleButton(
            text = stringResource(R.string.week_relapse_title),
            onClick = { showRelapse = !showRelapse },
            style = SommelleButtonStyle.Quiet,
        )
        if (showRelapse) {
            Text(stringResource(R.string.week_relapse_text), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun headline(s: WeekState): Pair<String, String> {
    val report: WeeklyReport? = s.report
    return when {
        !s.restriction -> stringResource(R.string.week_partial_title) to stringResource(R.string.week_partial_text)
        report != null -> {
            val eff = report.efficiency.orEmpty()
            val change = report.change.orEmpty()
            when (report.tone) {
                ReportTone.LONGER -> stringResource(R.string.week_longer_title) to stringResource(R.string.week_longer_text, eff, change)
                ReportTone.SHORTER -> stringResource(R.string.week_shorter_title) to stringResource(R.string.week_shorter_text, eff, change)
                ReportTone.STEADY -> stringResource(R.string.week_steady_title) to stringResource(R.string.week_steady_text, eff)
                ReportTone.AT_FLOOR -> stringResource(R.string.week_floor_title) to stringResource(R.string.week_floor_text, eff)
                ReportTone.REDUCTION_HELD -> stringResource(R.string.week_held_title) to stringResource(R.string.week_held_text, eff)
                ReportTone.AT_MAXIMUM -> stringResource(R.string.week_max_title) to stringResource(R.string.week_max_text, eff)
                ReportTone.MISSING_NIGHTS -> stringResource(R.string.week_missing_title) to
                    stringResource(R.string.week_missing_text, report.loggedNights, report.requiredNights)
            }
        }
        s.window != null -> stringResource(R.string.week_first_title) to stringResource(R.string.week_first_text)
        else -> stringResource(R.string.week_pending_title) to stringResource(R.string.week_pending_text)
    }
}

@Composable
private fun WindowCard(bed: String, wake: String) {
    val colors = windowCardColors()
    Surface(shape = MaterialTheme.shapes.large, color = colors.container, contentColor = colors.content) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(stringResource(R.string.week_window_current), style = MaterialTheme.typography.bodySmall, color = colors.muted)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.week_bedtime), style = MaterialTheme.typography.bodySmall, color = colors.muted)
                    Text(bed, style = MaterialTheme.typography.headlineMedium)
                }
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.week_waketime), style = MaterialTheme.typography.bodySmall, color = colors.muted)
                    Text(wake, style = MaterialTheme.typography.headlineMedium)
                }
            }
        }
    }
}

/**
 * Barres horizontales « au lit » (contour) et « dormi » (plein) : les deux séries se distinguent
 * par la forme, pas seulement par la couleur. TalkBack lit une description complète à la place.
 */
@Composable
private fun Chart(bars: List<WeekBar>, description: String) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = MaterialTheme.shapes.large,
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.5f)),
        shadowElevation = 1.dp,
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(stringResource(R.string.week_chart_title), style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
            if (bars.isEmpty()) {
                Text(stringResource(R.string.week_chart_empty), style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                return@Column
            }
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp), modifier = Modifier.clearAndSetSemantics { }) {
                Legend(outlined = true, label = stringResource(R.string.week_legend_bed))
                Legend(outlined = false, label = stringResource(R.string.week_legend_sleep))
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.clearAndSetSemantics { contentDescription = description },
            ) {
                bars.forEach { bar ->
                    val pct = if (bar.timeInBedFraction > 0f) {
                        ((bar.totalSleepFraction / bar.timeInBedFraction) * 100f).roundToInt().coerceIn(0, 100)
                    } else {
                        0
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(bar.label, style = MaterialTheme.typography.titleSmall)
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = colors.primaryContainer,
                                contentColor = colors.onPrimaryContainer,
                            ) {
                                Text(
                                    text = "$pct %",
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                        }
                        BarRow(bar.timeInBedFraction, bar.timeInBed, outlined = true)
                        BarRow(bar.totalSleepFraction, bar.totalSleep, outlined = false)
                    }
                }
            }
        }
    }
}

@Composable
private fun BarRow(fraction: Float, value: String, outlined: Boolean) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(50)
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Box(
            Modifier
                .fillMaxWidth(fraction.coerceIn(0.02f, 1f) * 0.75f)
                .height(if (outlined) 14.dp else 18.dp)
                .then(
                    if (outlined) {
                        Modifier
                            .background(colors.primary.copy(alpha = 0.14f), shape)
                            .border(1.dp, colors.primary.copy(alpha = 0.45f), shape)
                    } else {
                        Modifier.background(Brush.horizontalGradient(listOf(colors.primary, colors.secondary)), shape)
                    },
                ),
        )
        Spacer(Modifier.width(8.dp))
        Text(value, style = if (outlined) MaterialTheme.typography.bodySmall else MaterialTheme.typography.titleSmall)
    }
}

@Composable
private fun Legend(outlined: Boolean, label: String) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(50)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(width = 22.dp, height = 12.dp)
                .then(
                    if (outlined) {
                        Modifier
                            .background(colors.primary.copy(alpha = 0.14f), shape)
                            .border(1.dp, colors.primary.copy(alpha = 0.45f), shape)
                    } else {
                        Modifier.background(Brush.horizontalGradient(listOf(colors.primary, colors.secondary)), shape)
                    },
                ),
        )
        Spacer(Modifier.width(8.dp))
        Text(label, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
    }
}
