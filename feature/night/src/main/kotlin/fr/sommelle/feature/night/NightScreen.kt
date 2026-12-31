package fr.sommelle.feature.night

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.provider.Settings
import android.view.WindowManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import fr.sommelle.core.designsystem.SommelleColors
import fr.sommelle.core.designsystem.SommelleIcons
import fr.sommelle.core.presentation.BreathPhase
import fr.sommelle.core.presentation.BreathingPacer
import fr.sommelle.core.presentation.CognitiveShuffleDeck
import fr.sommelle.core.presentation.NightTool
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/** Fermeture automatique après 3 minutes sans toucher ni faire défiler l'écran. */
private const val AUTO_CLOSE_MILLIS = 180_000L

/** Durée de la règle du contrôle du stimulus (~20 minutes hors du lit, sans horloge). */
private const val STIMULUS_BELL_MILLIS = 20 * 60 * 1_000L

/** Luminosité de l'écran pendant l'affichage, très basse. */
private const val NIGHT_BRIGHTNESS = 0.05f

/** État du repère sonore doux en mode nuit. */
enum class BellState { IDLE, ACTIVE, DONE }

/**
 * Écran « Je n'arrive pas à dormir » : noir chaud sans lumière bleue, **aucune heure ni aucun
 * décompte numérique**, barre d'état masquée, luminosité abaissée, boîte à outils hors ligne
 * (contrôle du stimulus, respiration rythmée, relaxation musculaire progressive, brouillage cognitif).
 */
@Composable
fun NightScreen(onClose: () -> Unit) {
    val currentOnClose = rememberUpdatedState(onClose)
    val context = LocalContext.current
    val view = LocalView.current
    var bellState by remember { mutableStateOf(BellState.IDLE) }
    var selectedTool by rememberSaveable { mutableStateOf(NightTool.STIMULUS_CONTROL) }
    var pmrStep by rememberSaveable { mutableIntStateOf(0) }
    var shuffleWordIndex by rememberSaveable { mutableIntStateOf(0) }
    var shuffleLetterIndex by rememberSaveable { mutableIntStateOf(0) }

    DisposableEffect(bellState) {
        val window = context.findActivity()?.window
        val previousBrightness = window?.attributes?.screenBrightness ?: WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        window?.let { w ->
            w.attributes = w.attributes.apply { screenBrightness = NIGHT_BRIGHTNESS }
            if (bellState == BellState.ACTIVE) {
                w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            } else {
                w.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
        }
        controller?.hide(WindowInsetsCompat.Type.statusBars())
        onDispose {
            window?.let { w ->
                w.attributes = w.attributes.apply { screenBrightness = previousBrightness }
                w.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
            controller?.show(WindowInsetsCompat.Type.statusBars())
        }
    }

    var lastInteraction by remember { mutableIntStateOf(0) }
    LaunchedEffect(bellState, lastInteraction) {
        if (bellState != BellState.ACTIVE) {
            delay(AUTO_CLOSE_MILLIS)
            currentOnClose.value()
        }
    }

    LaunchedEffect(bellState) {
        if (bellState == BellState.ACTIVE) {
            withContext(Dispatchers.IO) { playGentleNightChime() }
            delay(STIMULUS_BELL_MILLIS)
            withContext(Dispatchers.IO) {
                playGentleNightChime()
                delay(1_800L)
                playGentleNightChime()
            }
            bellState = BellState.DONE
        }
    }

    val word = CognitiveShuffleDeck.wordAt(shuffleWordIndex)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        awaitPointerEvent(PointerEventPass.Initial)
                        lastInteraction++
                    }
                }
            },
    ) {
        NightContent(
            selectedTool = selectedTool,
            onSelectTool = { selectedTool = it },
            bellState = bellState,
            onStartBell = { bellState = BellState.ACTIVE },
            pmrStep = pmrStep,
            onPmrStep = { pmrStep = it },
            shuffleWordIndex = shuffleWordIndex,
            shuffleLetterIndex = shuffleLetterIndex,
            onNextLetter = {
                if (shuffleLetterIndex + 1 < word.length) {
                    shuffleLetterIndex++
                } else {
                    shuffleWordIndex++
                    shuffleLetterIndex = 0
                }
            },
            onNextWord = {
                shuffleWordIndex++
                shuffleLetterIndex = 0
            },
            onClose = onClose,
        )
    }
}

/** Version sans état pour les captures Paparazzi et les tests d'accessibilité. */
@Composable
fun NightContent(
    selectedTool: NightTool = NightTool.STIMULUS_CONTROL,
    onSelectTool: (NightTool) -> Unit = {},
    bellState: BellState = BellState.IDLE,
    onStartBell: () -> Unit = {},
    pmrStep: Int = 0,
    onPmrStep: (Int) -> Unit = {},
    shuffleWordIndex: Int = 0,
    shuffleLetterIndex: Int = 0,
    onNextLetter: () -> Unit = {},
    onNextWord: () -> Unit = {},
    onClose: () -> Unit = {},
) {
    val bg = SommelleColors.DarkBg
    val surface = SommelleColors.DarkSurface
    val ink = SommelleColors.DarkInk
    val muted = SommelleColors.DarkInkMuted
    val accent = SommelleColors.DarkAccent
    val divider = SommelleColors.DarkDivider
    val haptics = LocalHapticFeedback.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 24.dp, vertical = 24.dp),
    ) {
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(SommelleIcons.Moon, contentDescription = null, tint = muted, modifier = Modifier.size(30.dp))
                Text(
                    stringResource(R.string.night_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = ink,
                    modifier = Modifier.semantics { heading() },
                )
            }

            ToolSelector(
                selected = selectedTool,
                onSelect = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSelectTool(it)
                },
            )
            HorizontalDivider(thickness = 1.dp, color = divider)

            when (selectedTool) {
                NightTool.STIMULUS_CONTROL -> StimulusControlSection(bellState, onStartBell)
                NightTool.BREATHING -> BreathingSection()
                NightTool.PMR -> PmrSection(pmrStep, onPmrStep)
                NightTool.COGNITIVE_SHUFFLE -> CognitiveShuffleSection(
                    wordIndex = shuffleWordIndex,
                    letterIndex = shuffleLetterIndex,
                    onNextLetter = onNextLetter,
                    onNextWord = onNextWord,
                )
            }
        }

        HorizontalDivider(thickness = 1.dp, color = divider)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 14.dp)) {
            OutlinedButton(
                onClick = onClose,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                shape = RoundedCornerShape(4.dp),
                border = BorderStroke(1.dp, accent),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = surface,
                    contentColor = ink,
                ),
            ) {
                Text(stringResource(R.string.night_ok), style = MaterialTheme.typography.labelLarge)
            }
            if (bellState != BellState.ACTIVE) {
                Text(
                    stringResource(R.string.night_auto_close),
                    style = MaterialTheme.typography.bodySmall,
                    color = muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun ToolSelector(selected: NightTool, onSelect: (NightTool) -> Unit) {
    val items = listOf(
        NightTool.STIMULUS_CONTROL to R.string.night_tool_stimulus,
        NightTool.BREATHING to R.string.night_tool_breathing,
        NightTool.PMR to R.string.night_tool_pmr,
        NightTool.COGNITIVE_SHUFFLE to R.string.night_tool_shuffle,
    )
    Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { (tool, labelRes) ->
                    val isSelected = selected == tool
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = if (isSelected) SommelleColors.DarkContainer else SommelleColors.DarkSurface,
                        border = BorderStroke(1.dp, if (isSelected) SommelleColors.DarkAccent else SommelleColors.DarkBorder),
                        shadowElevation = 0.dp,
                        tonalElevation = 0.dp,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .selectable(selected = isSelected, role = Role.RadioButton) { onSelect(tool) },
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)) {
                            Text(
                                text = stringResource(labelRes),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (isSelected) SommelleColors.DarkInk else SommelleColors.DarkInkMuted,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StimulusControlSection(bellState: BellState, onStartBell: () -> Unit) {
    val ink = SommelleColors.DarkInk
    val muted = SommelleColors.DarkInkMuted
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Text(stringResource(R.string.night_intro), style = MaterialTheme.typography.bodyLarge, color = muted)
        NightStep(SommelleIcons.Door, stringResource(R.string.night_step_1))
        NightStep(SommelleIcons.Lamp, stringResource(R.string.night_step_2))
        NightStep(SommelleIcons.Bed, stringResource(R.string.night_step_3))
        when (bellState) {
            BellState.IDLE -> {
                Text(stringResource(R.string.night_bell_start), style = MaterialTheme.typography.bodyMedium, color = muted)
                OutlinedButton(
                    onClick = onStartBell,
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(1.dp, SommelleColors.DarkBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ink),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                ) {
                    Text(
                        stringResource(R.string.night_bell_enable),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            BellState.ACTIVE -> {
                Text(stringResource(R.string.night_bell_active), style = MaterialTheme.typography.bodyMedium, color = ink)
            }
            BellState.DONE -> {
                Text(stringResource(R.string.night_bell_done), style = MaterialTheme.typography.bodyLarge, color = ink)
            }
        }
    }
}

@Composable
private fun BreathingSection() {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val animatorsEnabled = remember(context) {
        runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
        }.getOrDefault(true)
    }
    var elapsedMs by remember { mutableLongStateOf(0L) }
    var previousPhase by remember { mutableStateOf(BreathPhase.INHALE) }

    LaunchedEffect(animatorsEnabled) {
        if (!animatorsEnabled) return@LaunchedEffect
        val step = 60L
        while (true) {
            delay(step)
            elapsedMs = (elapsedMs + step) % BreathingPacer.CYCLE_MS
            val nextPhase = BreathingPacer.at(elapsedMs).phase
            if (nextPhase != previousPhase) {
                previousPhase = nextPhase
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
        }
    }

    val breath = if (animatorsEnabled) BreathingPacer.at(elapsedMs) else BreathingPacer.at(2_000L)
    val phaseLabel = stringResource(
        if (breath.phase == BreathPhase.INHALE) R.string.night_breath_inhale else R.string.night_breath_exhale,
    )
    val description = stringResource(R.string.night_breath_hint)

    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Canvas(
            modifier = Modifier
                .size(180.dp)
                .semantics { contentDescription = "$phaseLabel. $description" },
        ) {
            val maxR = size.minDimension / 2f - 8.dp.toPx()
            drawCircle(
                color = SommelleColors.DarkDivider,
                radius = maxR,
                style = Stroke(width = 2.dp.toPx()),
            )
            drawCircle(
                color = SommelleColors.DarkAccent,
                radius = maxR * breath.radiusFraction,
                style = Stroke(width = 4.dp.toPx()),
            )
        }
        Text(phaseLabel, style = MaterialTheme.typography.headlineMedium, color = SommelleColors.DarkInk)
        Text(description, style = MaterialTheme.typography.bodyMedium, color = SommelleColors.DarkInkMuted, textAlign = TextAlign.Center)
    }
}

@Composable
private fun PmrSection(stepIndex: Int, onStepChange: (Int) -> Unit) {
    val steps = stringArrayResource(R.array.night_pmr_steps)
    val safeIndex = stepIndex.coerceIn(0, steps.lastIndex)
    val haptics = LocalHapticFeedback.current

    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Text(
            stringResource(R.string.night_pmr_intro),
            style = MaterialTheme.typography.bodyMedium,
            color = SommelleColors.DarkInkMuted,
        )
        Surface(
            shape = RoundedCornerShape(4.dp),
            color = SommelleColors.DarkSurface,
            border = BorderStroke(1.dp, SommelleColors.DarkBorder),
            shadowElevation = 0.dp,
            tonalElevation = 0.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                steps[safeIndex],
                style = MaterialTheme.typography.bodyLarge,
                color = SommelleColors.DarkInk,
                modifier = Modifier.padding(18.dp),
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onStepChange((safeIndex - 1).coerceAtLeast(0))
                },
                enabled = safeIndex > 0,
                shape = RoundedCornerShape(4.dp),
                border = BorderStroke(1.dp, SommelleColors.DarkBorder),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = SommelleColors.DarkInk),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.night_pmr_prev))
            }
            OutlinedButton(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onStepChange((safeIndex + 1).coerceAtMost(steps.lastIndex))
                },
                enabled = safeIndex < steps.lastIndex,
                shape = RoundedCornerShape(4.dp),
                border = BorderStroke(1.dp, SommelleColors.DarkAccent),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = SommelleColors.DarkInk),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.night_pmr_next))
            }
        }
    }
}

@Composable
private fun CognitiveShuffleSection(
    wordIndex: Int,
    letterIndex: Int,
    onNextLetter: () -> Unit,
    onNextWord: () -> Unit,
) {
    val word = CognitiveShuffleDeck.wordAt(wordIndex)
    val letter = CognitiveShuffleDeck.letterAt(wordIndex, letterIndex)
    val haptics = LocalHapticFeedback.current

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Text(
            stringResource(R.string.night_shuffle_intro),
            style = MaterialTheme.typography.bodyMedium,
            color = SommelleColors.DarkInkMuted,
            textAlign = TextAlign.Center,
        )
        Text(
            word,
            style = MaterialTheme.typography.bodyMedium,
            color = SommelleColors.DarkInkMuted,
        )
        Surface(
            shape = RoundedCornerShape(4.dp),
            color = SommelleColors.DarkSurface,
            border = BorderStroke(1.dp, SommelleColors.DarkAccent),
            shadowElevation = 0.dp,
            tonalElevation = 0.dp,
            modifier = Modifier.size(112.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    letter.toString(),
                    style = MaterialTheme.typography.displayLarge.copy(fontFamily = FontFamily.SansSerif),
                    color = SommelleColors.DarkInk,
                )
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onNextLetter()
                },
                shape = RoundedCornerShape(4.dp),
                border = BorderStroke(1.dp, SommelleColors.DarkAccent),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = SommelleColors.DarkInk),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.night_shuffle_next_letter))
            }
            TextButton(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onNextWord()
                },
                shape = RoundedCornerShape(4.dp),
                colors = ButtonDefaults.textButtonColors(contentColor = SommelleColors.DarkInkMuted),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.night_shuffle_new_word))
            }
        }
    }
}

@Composable
private fun NightStep(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(icon, contentDescription = null, tint = SommelleColors.DarkInk, modifier = Modifier.size(24.dp).padding(top = 2.dp))
        Spacer(Modifier.width(12.dp))
        Text(text, style = MaterialTheme.typography.bodyLarge, color = SommelleColors.DarkInk)
    }
}

private fun playGentleNightChime() {
    runCatching {
        val sampleRate = 24_000
        val durationSec = 1.6
        val numSamples = (sampleRate * durationSec).toInt()
        val samples = ShortArray(numSamples)
        val fundamental = 432.0
        val overtone = 648.0
        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            val attack = (t / 0.05).coerceAtMost(1.0)
            val decay = exp(-2.4 * t)
            val wave = 0.75 * sin(2.0 * PI * fundamental * t) + 0.25 * sin(2.0 * PI * overtone * t)
            val value = (wave * attack * decay * 0.20 * Short.MAX_VALUE).toInt()
            samples[i] = value.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build(),
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build(),
            )
            .setBufferSizeInBytes(samples.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        track.write(samples, 0, samples.size)
        track.play()
        Thread.sleep((durationSec * 1000).toLong() + 100L)
        track.release()
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
