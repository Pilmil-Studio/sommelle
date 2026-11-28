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
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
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
import fr.sommelle.core.designsystem.ScreenScaffold
import fr.sommelle.core.designsystem.YesNoButtons
import fr.sommelle.core.designsystem.SommelleButton
import fr.sommelle.core.designsystem.SommelleButtonStyle
import fr.sommelle.core.designsystem.SommelleColors
import fr.sommelle.core.designsystem.SommelleIcons
import fr.sommelle.core.model.Pathway
import fr.sommelle.core.model.SleepWindow
import fr.sommelle.core.presentation.DaytimeImpact
import fr.sommelle.core.presentation.RecentNightUi
import fr.sommelle.core.presentation.Texts
import fr.sommelle.core.presentation.WeekBadge
import fr.sommelle.core.presentation.WindowStep
import kotlinx.datetime.LocalDate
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
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(
                s.date,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            Surface(shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.primaryContainer) {
                Text(
                    text = when (s.badge) {
                        WeekBadge.OBSERVATION -> stringResource(R.string.home_badge_observation)
                        WeekBadge.PROGRAM_WEEK -> stringResource(R.string.home_badge_week, s.week)
                        WeekBadge.MAINTENANCE -> stringResource(R.string.home_badge_maintenance)
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                )
            }
        }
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
        is WindowStep.Current -> WindowCard(step.window, s.badge, s.week)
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

/** Carte bleu nuit de la maquette : coucher et lever en grand, et la raison en une phrase. */
@Composable
private fun WindowCard(window: SleepWindow, badge: WeekBadge, week: Int) {
    val bed = Texts.current().time(window.bedTime)
    Surface(shape = MaterialTheme.shapes.large, color = SommelleColors.Night, contentColor = SommelleColors.Cream) {
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Icon(SommelleIcons.Moon, contentDescription = null, tint = SommelleColors.Moon, modifier = Modifier.size(26.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    stringResource(R.string.home_window_title),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
                val startMin = window.bedTime.hour * 60 + window.bedTime.minute
                val endMin = window.wakeTime.hour * 60 + window.wakeTime.minute
                val minutes = (endMin - startMin).let { if (it <= 0) it + 24 * 60 else it }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.16f),
                    contentColor = SommelleColors.Cream,
                ) {
                    Text(
                        text = Texts.current().duration(kotlin.time.Duration.parse("${minutes}m")),
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TimeTile(stringResource(R.string.home_bedtime), bed, Modifier.weight(1f))
                TimeTile(stringResource(R.string.home_waketime), Texts.current().time(window.wakeTime), Modifier.weight(1f))
            }
            val windDown = Texts.current().time(window.bedTime.minusHours(1))
            val lastCaffeine = Texts.current().time(window.bedTime.minusHours(8))
            Text(stringResource(R.string.home_window_reason, bed), style = MaterialTheme.typography.bodyMedium)
            Text(
                stringResource(R.string.home_window_landmarks, windDown, lastCaffeine),
                style = MaterialTheme.typography.bodySmall,
                color = SommelleColors.LavenderOnNight,
            )
            if (badge == WeekBadge.PROGRAM_WEEK && week == 1) {
                Text(
                    stringResource(R.string.home_window_week1),
                    style = MaterialTheme.typography.bodySmall,
                    color = SommelleColors.LavenderOnNight,
                )
            } else if (badge == WeekBadge.MAINTENANCE) {
                Text(
                    stringResource(R.string.home_window_maintenance),
                    style = MaterialTheme.typography.bodySmall,
                    color = SommelleColors.LavenderOnNight,
                )
            }
        }
    }
}

@Composable
private fun TimeTile(label: String, value: String, modifier: Modifier) {
    Surface(modifier = modifier, shape = MaterialTheme.shapes.medium, color = Color.White.copy(alpha = 0.12f), contentColor = SommelleColors.Cream) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = SommelleColors.LavenderOnNight)
            val headline = MaterialTheme.typography.headlineMedium
            // « 12:30 am » : le suffixe plus petit garde l'heure sur une ligne dans la tuile.
            val suffix = value.substringAfterLast('\u00A0', "").takeIf { it == "am" || it == "pm" }
            val text = if (suffix == null) {
                AnnotatedString(value)
            } else {
                buildAnnotatedString {
                    append(value.removeSuffix(suffix))
                    withStyle(SpanStyle(fontSize = MaterialTheme.typography.titleMedium.fontSize)) { append(suffix) }
                }
            }
            // Sur un écran étroit ou avec une grande taille de texte, on réduit la taille plutôt que de couper l'heure.
            var style by remember(value) { mutableStateOf(headline) }
            Text(
                text,
                style = style,
                maxLines = 1,
                softWrap = false,
                onTextLayout = { if (it.didOverflowWidth && style.fontSize.value > 14f) style = style.copy(fontSize = style.fontSize * 0.9f) },
            )
        }
    }
}

@Composable
private fun InfoCard(title: String, text: String, action: (@Composable () -> Unit)? = null) {
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp) {
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
            Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            action?.invoke()
        }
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

    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(weekOffset, totalWeeks) {
                detectHorizontalDragGestures(
                    onDragStart = { totalDrag = 0f },
                    onDragEnd = {
                        if (totalDrag < -50f && weekOffset > 0) {
                            weekOffset--
                        } else if (totalDrag > 50f && weekOffset < totalWeeks - 1) {
                            weekOffset++
                        }
                    },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        totalDrag += dragAmount
                    }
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
            IconButton(onClick = { weekOffset++ }, enabled = weekOffset < totalWeeks - 1) {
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
            IconButton(onClick = { weekOffset-- }, enabled = weekOffset > 0) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = stringResource(R.string.home_nights_next))
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            currentNights.forEach { night ->
                // Aucune couleur d'alerte sur des données de suivi : une nuit à remplir est une tuile neutre en contour.
                val containerColor = when {
                    night.isFilled -> colors.primaryContainer
                    night.isMissingToFill -> SommelleColors.Amber.copy(alpha = 0.16f)
                    else -> colors.surfaceVariant.copy(alpha = 0.35f)
                }
                val contentColor = when {
                    night.isFilled -> colors.onPrimaryContainer
                    night.isMissingToFill -> colors.onSurface
                    else -> colors.onSurfaceVariant
                }
                val borderColor = when {
                    night.isMissingToFill -> SommelleColors.Amber
                    night.isFilled -> colors.primary.copy(alpha = 0.5f)
                    else -> colors.outlineVariant.copy(alpha = 0.3f)
                }
                val dateText = Texts.current().longDate(night.date)
                val description = when {
                    night.isFilled -> stringResource(R.string.home_night_desc_filled, dateText)
                    night.isMissingToFill -> stringResource(R.string.home_night_desc_missing, dateText)
                    else -> dateText
                }

                Surface(
                    onClick = { onNightClick(night.date) },
                    shape = RoundedCornerShape(12.dp),
                    color = containerColor,
                    border = BorderStroke(1.dp, borderColor),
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
                            text = night.dayLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = contentColor.copy(alpha = 0.8f),
                        )
                        Text(
                            text = night.dayNumber,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = contentColor,
                        )
                        if (night.isMissingToFill) {
                            // Un crayon plutôt qu'un libellé : sept tuiles sur la largeur, « à remplir » se coupait en pleine lettre.
                            // Le sens est porté par la description de la tuile (home_night_desc_missing).
                            Icon(
                                Icons.Filled.Edit,
                                contentDescription = null,
                                tint = contentColor.copy(alpha = 0.8f),
                                modifier = Modifier.padding(top = 1.dp).size(14.dp),
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .padding(top = 3.dp)
                                    .size(5.dp)
                                    .background(
                                        color = if (night.isFilled) colors.primary else Color.Transparent,
                                        shape = CircleShape,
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
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.primaryContainer) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                stringResource(R.string.home_impact_title),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
                stringResource(R.string.home_impact_question),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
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
}

/** Question du bilan hebdomadaire : tant qu'elle n'a pas de réponse, la fenêtre de la semaine n'est pas recalculée. */
@Composable
private fun SleepinessCheckCard(onAnswer: (Boolean) -> Unit) {
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.primaryContainer) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                stringResource(R.string.home_sleepiness_title),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
                stringResource(R.string.home_sleepiness_question),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                stringResource(R.string.home_sleepiness_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            YesNoButtons(onYes = { onAnswer(true) }, onNo = { onAnswer(false) })
        }
    }
}
