package fr.sommelle.feature.home

import fr.sommelle.core.model.*

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.IconButton
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.sommelle.core.data.SommelleRepository
import fr.sommelle.core.designsystem.ChoiceGrid
import fr.sommelle.core.designsystem.FlatSection
import fr.sommelle.core.designsystem.ScreenScaffold
import fr.sommelle.core.designsystem.SectionLabel
import fr.sommelle.core.designsystem.YesNoButtons
import fr.sommelle.core.designsystem.SommelleButton
import fr.sommelle.core.designsystem.SommelleButtonStyle
import fr.sommelle.core.designsystem.SommelleIcons
import fr.sommelle.core.model.Pathway
import fr.sommelle.core.model.SleepWindow
import fr.sommelle.core.presentation.DaytimeImpact
import fr.sommelle.core.presentation.RecentNightUi
import fr.sommelle.core.presentation.Texts
import fr.sommelle.core.presentation.ProgramPhase
import fr.sommelle.core.presentation.WindowStep
import kotlinx.datetime.LocalDate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle

@Composable
fun HomeScreen(
    repository: SommelleRepository,
    onFillNight: (LocalDate) -> Unit,
    onChooseWakeTime: () -> Unit,
    onCantSleep: () -> Unit,
    onOpenWeek: () -> Unit = {},
) {
    val viewModel: HomeViewModel = viewModel { HomeViewModel(repository) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val s = state ?: return
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(HOME_PREFS, Context.MODE_PRIVATE) }
    var promptDismissed by remember { mutableStateOf(prefs.getBoolean(KEY_REMINDER_PROMPT_DISMISSED, false)) }
    val reminders by repository.reminderSettings.collectAsStateWithLifecycle(initialValue = null)
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) viewModel.enableReminders()
    }
    HomeContent(
        s,
        onFillNight,
        onChooseWakeTime,
        onCantSleep,
        onDaytimeImpact = viewModel::saveDaytimeImpact,
        onSleepinessAnswer = viewModel::answerSleepiness,
        onOpenWeek = onOpenWeek,
        showReminderPrompt = !promptDismissed && reminders?.morningEnabled == false,
        onEnableReminders = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
                permission.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                viewModel.enableReminders()
            }
        },
        onDismissReminders = {
            prefs.edit().putBoolean(KEY_REMINDER_PROMPT_DISMISSED, true).apply()
            promptDismissed = true
        },
    )
}

private const val HOME_PREFS = "home"
private const val KEY_REMINDER_PROMPT_DISMISSED = "reminder_prompt_dismissed"


/** Accueil sans état ni dépendance : affiché tel quel dans les captures d'écran de la documentation. */
@Composable
fun HomeContent(
    s: HomeState,
    onFillNight: (LocalDate) -> Unit,
    onChooseWakeTime: () -> Unit,
    onCantSleep: () -> Unit,
    onDaytimeImpact: (Int) -> Unit = {},
    onSleepinessAnswer: (LocalDate, Boolean) -> Unit = { _, _ -> },
    onOpenWeek: () -> Unit = {},
    showReminderPrompt: Boolean = false,
    onEnableReminders: () -> Unit = {},
    onDismissReminders: () -> Unit = {},
) {
    val diaryAvailable = s.pathway != Pathway.OUT_OF_SCOPE
    ScreenScaffold(
        bottom = {
            if (diaryAvailable) {
                SommelleButton(
                    text = stringResource(R.string.home_cant_sleep),
                    onClick = onCantSleep,
                    style = SommelleButtonStyle.Outlined,
                    icon = SommelleIcons.Moon,
                )
            }
        },
    ) {
        Header(s)
        s.pendingSleepinessCheck?.let { date -> SleepinessCheckCard { onSleepinessAnswer(date, it) } }
        if (s.hasPendingWindowProposal) {
            InfoCard(
                title = stringResource(R.string.home_proposal_title),
                text = stringResource(R.string.home_proposal_text),
            ) {
                SommelleButton(stringResource(R.string.home_proposal_button), onOpenWeek)
            }
        }
        var impactLater by rememberSaveable { mutableStateOf(false) }
        if (s.askDaytimeImpact && !impactLater) DaytimeImpactCard(onDaytimeImpact, onLater = { impactLater = true })
        ProgramCard(s, onChooseWakeTime)
        if (diaryAvailable) DiarySection(s, onFillNight)
        if (diaryAvailable && showReminderPrompt) ReminderPromptCard(onEnableReminders, onDismissReminders)
    }
}

/** Pour les personnes entrées dans le programme avant que les rappels soient proposés à l'accueil. */
@Composable
private fun ReminderPromptCard(onEnable: () -> Unit, onDismiss: () -> Unit) {
    InfoCard(
        title = stringResource(R.string.home_reminder_title),
        text = stringResource(R.string.home_reminder_text),
    ) {
        SommelleButton(stringResource(R.string.home_reminder_enable), onEnable)
        SommelleButton(stringResource(R.string.home_reminder_dismiss), onDismiss, style = SommelleButtonStyle.Quiet)
    }
}

@Composable
private fun Header(s: HomeState) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            s.date.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SectionLabel(
            text = when (s.phase) {
                ProgramPhase.OBSERVATION -> stringResource(R.string.home_phase_observation)
                ProgramPhase.PROGRAM_WEEK -> stringResource(R.string.home_phase_week, s.week)
                ProgramPhase.MAINTENANCE -> stringResource(R.string.home_phase_maintenance)
            },
        )
        Text(
            stringResource(R.string.home_hello),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.semantics { heading() },
        )
    }
}

@Composable
private fun ProgramCard(s: HomeState, onChooseWakeTime: () -> Unit) {
    when (val step = s.step) {
        is WindowStep.Current -> WindowCard(step.window, s.phase, s.week)
        is WindowStep.Baseline -> InfoCard(
            title = stringResource(R.string.home_baseline_title),
            text = pluralStringResource(R.plurals.home_baseline_text, step.daysLeft, step.daysLeft),
        )
        is WindowStep.BaselineExtended -> InfoCard(
            title = stringResource(R.string.home_extended_title),
            text = stringResource(R.string.home_extended_text, step.loggedNights, step.requiredNights),
        )
        is WindowStep.NeedsWakeTime -> InfoCard(
            title = stringResource(R.string.home_wake_title),
            text = stringResource(R.string.home_wake_text),
        ) {
            SommelleButton(stringResource(R.string.home_wake_button), onChooseWakeTime)
        }
        else -> when (s.pathway) {
            Pathway.OUT_OF_SCOPE -> InfoCard(stringResource(R.string.home_out_title), stringResource(R.string.home_out_text))
            else -> InfoCard(stringResource(R.string.home_partial_title), stringResource(R.string.home_partial_text))
        }
    }
}

/** Section fenêtre de sommeil avec cadran 24 h dessiné en Canvas (objet-outil sobre, un seul accent). */
@Composable
private fun WindowCard(window: SleepWindow, phase: ProgramPhase, week: Int) {
    val colors = MaterialTheme.colorScheme
    val bed = Texts.current().time(window.bedTime)
    val wake = Texts.current().time(window.wakeTime)
    val startMin = window.bedTime.hour * 60 + window.bedTime.minute
    val endMin = window.wakeTime.hour * 60 + window.wakeTime.minute
    val minutes = (endMin - startMin).let { if (it <= 0) it + 24 * 60 else it }
    val durationText = Texts.current().duration(kotlin.time.Duration.parse("${minutes}m"))

    FlatSection(label = stringResource(R.string.home_window_title)) {
        val largeText = LocalDensity.current.fontScale >= 1.3f
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SleepWindowDialCanvas(
                startMinuteOfDay = startMin,
                durationMinutes = minutes,
                description = "${stringResource(R.string.home_window_title)} : $bed – $wake ($durationText)",
                modifier = Modifier.size(116.dp),
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = durationText,
                    style = MaterialTheme.typography.displaySmall,
                    color = colors.primary,
                )
                if (!largeText) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        TimeTile(stringResource(R.string.home_bedtime), bed, Modifier.weight(1f))
                        TimeTile(stringResource(R.string.home_waketime), wake, Modifier.weight(1f))
                    }
                }
            }
        }
        if (largeText) {
            TimeTile(stringResource(R.string.home_bedtime), bed, Modifier.fillMaxWidth())
            TimeTile(stringResource(R.string.home_waketime), wake, Modifier.fillMaxWidth())
        }
        val windDown = Texts.current().time(window.bedTime.minusHours(1))
        val lastCaffeine = Texts.current().time(window.bedTime.minusHours(8))
        Text(
            stringResource(R.string.home_window_reason, bed),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onBackground,
        )
        Text(
            stringResource(R.string.home_window_landmarks, windDown, lastCaffeine),
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurfaceVariant,
        )
        if (phase == ProgramPhase.PROGRAM_WEEK && week == 1) {
            Text(
                stringResource(R.string.home_window_week1),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        } else if (phase == ProgramPhase.MAINTENANCE) {
            Text(
                stringResource(R.string.home_window_maintenance),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

/** Cadran 24 h de la fenêtre de sommeil : minuit en haut, midi en bas, arc plein en accent unique. */
@Composable
private fun SleepWindowDialCanvas(
    startMinuteOfDay: Int,
    durationMinutes: Int,
    description: String,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Canvas(modifier = modifier.semantics { contentDescription = description }) {
        val stroke = 10.dp.toPx()
        val inset = stroke / 2f + 4.dp.toPx()
        val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = arcSize.width / 2f

        drawArc(
            color = colors.outlineVariant,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = stroke),
        )
        val startAngle = -90f + (startMinuteOfDay / 1440f) * 360f
        val sweepAngle = (durationMinutes.coerceIn(0, 1440) / 1440f) * 360f
        drawArc(
            color = colors.primary,
            startAngle = startAngle,
            sweepAngle = sweepAngle,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt),
        )
        // Quatre repères sobres (0 h, 6 h, 12 h, 18 h).
        listOf(0, 90, 180, 270).forEach { deg ->
            val rad = ((deg - 90) * PI / 180.0)
            val inner = radius - stroke * 0.9f
            val outer = radius + stroke * 0.9f
            drawLine(
                color = colors.outline,
                start = Offset(center.x + (inner * cos(rad)).toFloat(), center.y + (inner * sin(rad)).toFloat()),
                end = Offset(center.x + (outer * cos(rad)).toFloat(), center.y + (outer * sin(rad)).toFloat()),
                strokeWidth = 1.5.dp.toPx(),
            )
        }
    }
}

@Composable
private fun TimeTile(label: String, value: String, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(4.dp),
        color = colors.primaryContainer,
        contentColor = colors.onPrimaryContainer,
        border = BorderStroke(1.dp, colors.outlineVariant),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
    ) {
        Column(Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
            val baseStyle = MaterialTheme.typography.titleMedium
            val suffix = value.substringAfterLast('\u00A0', "").takeIf { it == "am" || it == "pm" }
            val text = if (suffix == null) {
                AnnotatedString(value)
            } else {
                buildAnnotatedString {
                    append(value.removeSuffix(suffix))
                    withStyle(SpanStyle(fontSize = MaterialTheme.typography.bodySmall.fontSize)) { append(suffix) }
                }
            }
            var style by remember(value) { mutableStateOf(baseStyle) }
            Text(
                text,
                style = style.copy(fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace, fontFeatureSettings = "tnum"),
                maxLines = 1,
                softWrap = false,
                onTextLayout = { if (it.didOverflowWidth && style.fontSize.value > 12f) style = style.copy(fontSize = style.fontSize * 0.9f) },
            )
        }
    }
}

@Composable
private fun InfoCard(title: String, text: String, action: (@Composable () -> Unit)? = null) {
    FlatSection {
        Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
        Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        action?.invoke()
    }
}

@Composable
private fun DiarySection(s: HomeState, onFillNight: (LocalDate) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        val missing = s.nightsToFill.firstOrNull()
        if (missing != null) {
            Text(
                stringResource(R.string.home_night_missing, Texts.current().nightLabel(missing).replaceFirstChar { it.lowercase() }),
                style = MaterialTheme.typography.bodyLarge,
            )
            SommelleButton(
                text = stringResource(R.string.home_fill_night),
                onClick = { onFillNight(missing) },
                style = SommelleButtonStyle.Accent,
                icon = Icons.Filled.Edit,
            )
        } else {
            Text(stringResource(R.string.home_night_done), style = MaterialTheme.typography.bodyLarge)
            SommelleButton(
                text = stringResource(R.string.home_fix_night),
                onClick = { onFillNight(s.lastNight) },
                style = SommelleButtonStyle.Quiet,
            )
        }

        if (s.recentNights.isNotEmpty()) {
            RecentNightsStrip(
                recentNights = s.recentNights,
                onNightClick = onFillNight,
            )
        }
    }
}

@Composable
private fun RecentNightsStrip(
    recentNights: List<RecentNightUi>,
    onNightClick: (LocalDate) -> Unit,
) {
    var weekOffset by rememberSaveable { mutableIntStateOf(0) }
    var totalDrag by remember { mutableFloatStateOf(0f) }
    val totalWeeks = (recentNights.size / 7).coerceAtLeast(1)
    val currentNights = remember(recentNights, weekOffset) {
        val end = recentNights.size - weekOffset * 7
        val start = (end - 7).coerceAtLeast(0)
        if (start < end) recentNights.subList(start, end) else recentNights.takeLast(7)
    }
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current

    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(weekOffset, totalWeeks) {
                detectHorizontalDragGestures(
                    onDragStart = { totalDrag = 0f },
                    onDragEnd = {
                        if (totalDrag < -50f && weekOffset > 0) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            weekOffset--
                        } else if (totalDrag > 50f && weekOffset < totalWeeks - 1) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            weekOffset++
                        }
                    },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        totalDrag += dragAmount
                    },
                )
            }
            .padding(top = 4.dp),
    ) {
        // Flèches en plus du glissement : tout le monde n'arrive pas à faire le geste (WCAG 2.5.1).
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    weekOffset++
                },
                enabled = weekOffset < totalWeeks - 1,
            ) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = stringResource(R.string.home_nights_previous))
            }
            if (weekOffset > 0 && currentNights.isNotEmpty()) {
                val first = currentNights.first().date
                val last = currentNights.last().date
                Text(
                    text = "${Texts.current().shortNight(first)} – ${Texts.current().shortNight(last)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.primary,
                )
            }
            IconButton(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    weekOffset--
                },
                enabled = weekOffset > 0,
            ) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = stringResource(R.string.home_nights_next))
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            currentNights.forEach { night ->
                // Un seul accent : nuit remplie = conteneur teinté, nuit à remplir = bordure accentuée, autre = neutre.
                val containerColor = when {
                    night.isFilled -> colors.primaryContainer
                    night.isMissingToFill -> colors.surface
                    else -> colors.background
                }
                val contentColor = when {
                    night.isFilled -> colors.onPrimaryContainer
                    night.isMissingToFill -> colors.onSurface
                    else -> colors.onSurfaceVariant
                }
                val borderColor = when {
                    night.isMissingToFill -> colors.primary
                    night.isFilled -> colors.outline
                    else -> colors.outlineVariant
                }
                val dateText = Texts.current().longDate(night.date)
                val description = when {
                    night.isFilled -> stringResource(R.string.home_night_desc_filled, dateText)
                    night.isMissingToFill -> stringResource(R.string.home_night_desc_missing, dateText)
                    else -> dateText
                }

                Surface(
                    onClick = { onNightClick(night.date) },
                    shape = RoundedCornerShape(4.dp),
                    color = containerColor,
                    border = BorderStroke(1.dp, borderColor),
                    shadowElevation = 0.dp,
                    tonalElevation = 0.dp,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 54.dp)
                        .semantics(mergeDescendants = true) { contentDescription = description },
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp),
                    ) {
                        Text(
                            text = night.dayLabel.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = contentColor,
                        )
                        Text(
                            text = night.dayNumber,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = contentColor,
                        )
                        if (night.isMissingToFill) {
                            Icon(
                                Icons.Filled.Edit,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.padding(top = 1.dp).size(14.dp),
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .padding(top = 3.dp)
                                    .size(5.dp)
                                    .background(
                                        color = if (night.isFilled) colors.primary else Color.Transparent,
                                        shape = RoundedCornerShape(1.dp),
                                    ),
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Ressenti de la journée, demandé au début puis en fin de programme pour le bilan avant/après. */
@Composable
private fun DaytimeImpactCard(onAnswer: (Int) -> Unit, onLater: () -> Unit) {
    val labels = listOf(
        R.string.home_impact_0, R.string.home_impact_1, R.string.home_impact_2, R.string.home_impact_3, R.string.home_impact_4,
    )
    FlatSection(label = stringResource(R.string.home_impact_title)) {
        Text(
            stringResource(R.string.home_impact_question),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.semantics { heading() },
        )
        ChoiceGrid(
            options = DaytimeImpact.SCALE.toList(),
            selected = null,
            label = { stringResource(labels[it]) },
            onSelect = onAnswer,
            columns = 1,
        )
        SommelleButton(stringResource(R.string.home_impact_later), onLater, style = SommelleButtonStyle.Quiet)
    }
}

/** Question du bilan hebdomadaire : tant qu'elle n'a pas de réponse, la fenêtre de la semaine n'est pas recalculée. */
@Composable
private fun SleepinessCheckCard(onAnswer: (Boolean) -> Unit) {
    FlatSection(label = stringResource(R.string.home_sleepiness_title)) {
        Text(
            stringResource(R.string.home_sleepiness_question),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            stringResource(R.string.home_sleepiness_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        YesNoButtons(onYes = { onAnswer(true) }, onNo = { onAnswer(false) })
        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
    }
}
