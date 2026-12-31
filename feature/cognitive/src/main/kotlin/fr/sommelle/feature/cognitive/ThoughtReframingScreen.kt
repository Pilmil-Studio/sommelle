package fr.sommelle.feature.cognitive

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import fr.sommelle.core.data.SommelleRepository
import fr.sommelle.core.designsystem.BackPill
import fr.sommelle.core.designsystem.FlatSection
import fr.sommelle.core.designsystem.ScreenScaffold
import fr.sommelle.core.designsystem.ScreenTitle
import fr.sommelle.core.designsystem.SectionLabel
import fr.sommelle.core.designsystem.SommelleButton
import fr.sommelle.core.designsystem.SommelleButtonStyle
import fr.sommelle.core.designsystem.StepProgress
import fr.sommelle.core.presentation.CognitiveDistortion
import fr.sommelle.core.presentation.Texts
import fr.sommelle.core.presentation.ThoughtRecord

@Composable
fun ThoughtReframingScreen(repository: SommelleRepository, onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs =
        remember(context) { context.getSharedPreferences(ThoughtReframingStore.PREFS_NAME, Context.MODE_PRIVATE) }
    var records by remember { mutableStateOf(ThoughtReframingStore.load(prefs)) }

    ThoughtReframingContent(
        records = records,
        onSave = { thought, distortion, facts, balanced ->
            val record = ThoughtRecord(
                id = "${repository.today()}-${System.nanoTime()}",
                createdOn = repository.today(),
                automaticThought = thought.trim(),
                distortion = distortion,
                facts = facts.trim(),
                balancedThought = balanced.trim(),
            )
            records = ThoughtReframingStore.add(prefs, record)
        },
        onClearAll = {
            ThoughtReframingStore.clear(prefs)
            records = emptyList()
        },
        onBack = onBack,
    )
}

/** Outil local de restructuration cognitive guidée en 4 étapes, sans état pour les captures Paparazzi. */
@Composable
fun ThoughtReframingContent(
    records: List<ThoughtRecord>,
    onSave: (String, CognitiveDistortion?, String, String) -> Unit,
    onClearAll: () -> Unit,
    onBack: () -> Unit,
    initialStep: Int = 1,
    initialThought: String = "",
    initialDistortion: CognitiveDistortion? = null,
    initialFacts: String = "",
    initialBalanced: String = "",
) {
    var step by rememberSaveable { mutableIntStateOf(initialStep.coerceIn(1, 4)) }
    var thought by rememberSaveable { mutableStateOf(initialThought) }
    var distortion by rememberSaveable { mutableStateOf(initialDistortion) }
    var facts by rememberSaveable { mutableStateOf(initialFacts) }
    var balanced by rememberSaveable { mutableStateOf(initialBalanced) }
    var confirmClear by rememberSaveable { mutableStateOf(false) }
    var savedBanner by rememberSaveable { mutableStateOf(false) }

    val examples = stringArrayResource(R.array.reframe_examples)
    val canAdvance = when (step) {
        1 -> thought.isNotBlank()
        4 -> balanced.isNotBlank()
        else -> true
    }

    ScreenScaffold(
        bottom = {
            if (step < 4) {
                SommelleButton(
                    text = stringResource(R.string.reframe_next),
                    enabled = canAdvance,
                    onClick = { step++ },
                )
            } else {
                SommelleButton(
                    text = stringResource(R.string.reframe_save),
                    enabled = canAdvance,
                    onClick = {
                        onSave(thought, distortion, facts, balanced)
                        thought = ""
                        distortion = null
                        facts = ""
                        balanced = ""
                        step = 1
                        savedBanner = true
                    },
                )
            }
            if (step > 1) {
                SommelleButton(
                    text = stringResource(R.string.reframe_prev),
                    style = SommelleButtonStyle.Quiet,
                    onClick = { step-- },
                )
            }
        },
    ) {
        BackPill(onBack)
        ScreenTitle(stringResource(R.string.reframe_title))
        StepProgress(current = step, total = 4)

        if (savedBanner) {
            Text(
                stringResource(R.string.reframe_saved),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        when (step) {
            1 -> {
                FlatSection(label = stringResource(R.string.reframe_step_1_label)) {
                    OutlinedTextField(
                        value = thought,
                        onValueChange = {
                            thought = it
                            savedBanner = false
                        },
                        label = { Text(stringResource(R.string.reframe_step_1_prompt)) },
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                    )
                    SectionLabel(stringResource(R.string.reframe_examples_label))
                    examples.forEach { example ->
                        Surface(
                            onClick = {
                                thought = example
                                savedBanner = false
                            },
                            shape = RoundedCornerShape(4.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            shadowElevation = 0.dp,
                            tonalElevation = 0.dp,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        ) {
                            Text(
                                text = example,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            )
                        }
                    }
                }
            }
            2 -> {
                FlatSection(label = stringResource(R.string.reframe_step_2_label)) {
                    Text(stringResource(R.string.reframe_step_2_prompt), style = MaterialTheme.typography.bodyMedium)
                    Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        CognitiveDistortion.entries.forEach { item ->
                            val selected = distortion == item
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
                                shadowElevation = 0.dp,
                                tonalElevation = 0.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .selectable(selected = selected, role = Role.RadioButton) {
                                        distortion = if (selected) null else item
                                    },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = stringResource(item.labelRes()),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }
            }
            3 -> {
                FlatSection(label = stringResource(R.string.reframe_step_3_label)) {
                    Text(thought, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedTextField(
                        value = facts,
                        onValueChange = { facts = it },
                        label = { Text(stringResource(R.string.reframe_step_3_prompt)) },
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                    )
                }
            }
            else -> {
                FlatSection(label = stringResource(R.string.reframe_step_4_label)) {
                    Text(thought, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (facts.isNotBlank()) {
                        Text(facts, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    OutlinedTextField(
                        value = balanced,
                        onValueChange = { balanced = it },
                        label = { Text(stringResource(R.string.reframe_step_4_prompt)) },
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                    )
                }
            }
        }

        if (records.isNotEmpty()) {
            FlatSection(label = stringResource(R.string.reframe_history_title)) {
                records.forEachIndexed { index, record ->
                    if (index > 0) HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            Texts.current().longDate(record.createdOn).uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(record.automaticThought, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        record.distortion?.let {
                            Text(
                                stringResource(it.labelRes()),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Text(record.balancedThought, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground)
                    }
                }
                SommelleButton(
                    text = stringResource(R.string.reframe_clear),
                    style = SommelleButtonStyle.Quiet,
                    onClick = { confirmClear = true },
                )
            }
        }
    }

    if (confirmClear) {
        AlertDialog(
            shape = RoundedCornerShape(4.dp),
            tonalElevation = 0.dp,
            onDismissRequest = { confirmClear = false },
            title = { Text(stringResource(R.string.reframe_clear_title)) },
            text = { Text(stringResource(R.string.reframe_clear_text)) },
            confirmButton = {
                TextButton(shape = RoundedCornerShape(4.dp), onClick = {
                    confirmClear = false
                    onClearAll()
                }) { Text(stringResource(R.string.reframe_clear)) }
            },
            dismissButton = {
                TextButton(shape = RoundedCornerShape(4.dp), onClick = { confirmClear = false }) { Text(stringResource(R.string.reframe_cancel)) }
            },
        )
    }
}

@StringRes
private fun CognitiveDistortion.labelRes(): Int = when (this) {
    CognitiveDistortion.CATASTROPHIZING -> R.string.reframe_dist_catastrophizing
    CognitiveDistortion.ALL_OR_NOTHING -> R.string.reframe_dist_all_or_nothing
    CognitiveDistortion.FORTUNE_TELLING -> R.string.reframe_dist_fortune_telling
    CognitiveDistortion.LOSS_OF_CONTROL -> R.string.reframe_dist_loss_of_control
    CognitiveDistortion.OVERGENERALIZATION -> R.string.reframe_dist_overgeneralization
}
