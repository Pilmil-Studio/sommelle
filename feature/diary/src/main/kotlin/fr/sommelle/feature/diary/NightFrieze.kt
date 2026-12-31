package fr.sommelle.feature.diary

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import fr.sommelle.core.model.of
import fr.sommelle.core.presentation.Texts
import kotlinx.datetime.LocalTime
import kotlin.math.roundToInt

/**
 * Échelle de la frise nocturne : de 18 h la veille à 11 h 45 le matin, par pas de 15 minutes.
 * S'arrêter avant midi évite de basculer vers la veille selon le contrat horaire de DiaryDraft.
 */
object NightFriezeScale {
    const val START_HOUR: Int = 18
    const val STEP_MINUTES: Int = 15
    const val MAX_OFFSET: Int = 17 * 60 + 45

    fun timeToOffset(time: LocalTime): Int {
        val minuteOfDay = time.hour * 60 + time.minute
        val raw = when {
            minuteOfDay >= START_HOUR * 60 -> minuteOfDay - START_HOUR * 60
            minuteOfDay < 12 * 60 -> minuteOfDay + (24 - START_HOUR) * 60
            else -> 0
        }
        return snap(raw)
    }

    fun offsetToTime(offsetMinutes: Int): LocalTime {
        val clamped = snap(offsetMinutes)
        val total = (START_HOUR * 60 + clamped) % (24 * 60)
        return LocalTime.of(total / 60, total % 60)
    }

    fun snap(offsetMinutes: Int): Int {
        val bounded = offsetMinutes.coerceIn(0, MAX_OFFSET)
        return ((bounded + STEP_MINUTES / 2) / STEP_MINUTES) * STEP_MINUTES
    }

    fun clampBedOffset(candidate: Int, wakeOffset: Int): Int {
        val maxBed = (wakeOffset - STEP_MINUTES).coerceAtLeast(0)
        return snap(candidate).coerceAtMost(maxBed)
    }

    fun clampWakeOffset(candidate: Int, bedOffset: Int): Int {
        val minWake = (bedOffset + STEP_MINUTES).coerceAtMost(MAX_OFFSET)
        return snap(candidate).coerceAtLeast(minWake)
    }
}

/**
 * Frise nocturne neutre à deux poignées (coucher et réveil).
 * Aucun score, pourcentage ou couleur d'évaluation ; les lignes du récapitulatif restent l'équivalent par appui simple.
 * Le glissement reste local jusqu'au relâcher afin qu'un dépassement suivi d'un retour ne décale pas l'extinction ni le lever.
 */
@Composable
fun NightFrieze(
    bedTime: LocalTime,
    finalWake: LocalTime,
    onBedTimeChange: (LocalTime) -> Unit,
    onFinalWakeChange: (LocalTime) -> Unit,
    modifier: Modifier = Modifier,
) {
    val texts = Texts.current()
    val modelBedOffset = NightFriezeScale.timeToOffset(bedTime)
    val modelWakeOffset = NightFriezeScale.timeToOffset(finalWake).coerceAtLeast(modelBedOffset)

    var draggingBedOffset by remember { mutableStateOf<Int?>(null) }
    var draggingWakeOffset by remember { mutableStateOf<Int?>(null) }

    val bedOffset = draggingBedOffset ?: modelBedOffset
    val wakeOffset = draggingWakeOffset ?: modelWakeOffset

    val displayedBedTime = draggingBedOffset?.let { NightFriezeScale.offsetToTime(it) } ?: bedTime
    val displayedWakeTime = draggingWakeOffset?.let { NightFriezeScale.offsetToTime(it) } ?: finalWake

    val bedText = texts.time(displayedBedTime)
    val wakeText = texts.time(displayedWakeTime)

    val colors = MaterialTheme.colorScheme
    val friezeDescription = stringResource(R.string.diary_frieze_description, bedText, wakeText)
    val bedLabel = stringResource(R.string.diary_row_bed)
    val wakeLabel = stringResource(R.string.diary_row_final)
    val bedHandleDescription = stringResource(R.string.diary_frieze_bed_handle, bedText)
    val wakeHandleDescription = stringResource(R.string.diary_frieze_wake_handle, wakeText)
    val minus15Label = stringResource(R.string.diary_frieze_minus_15)
    val plus15Label = stringResource(R.string.diary_frieze_plus_15)

    val haptics = LocalHapticFeedback.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(4.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) { contentDescription = friezeDescription },
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(horizontalAlignment = Alignment.Start) {
                    Text(bedLabel, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    Text(bedText, style = MaterialTheme.typography.titleLarge, color = colors.onSurface)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(wakeLabel, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    Text(wakeText, style = MaterialTheme.typography.titleLarge, color = colors.onSurface)
                }
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                val handleSize = 48.dp
                val density = LocalDensity.current
                val handlePx = with(density) { handleSize.toPx() }
                val halfHandlePx = handlePx / 2f
                val trackWidthPx = (constraints.maxWidth.toFloat() - handlePx).coerceAtLeast(1f)
                val midnightFraction = 360f / NightFriezeScale.MAX_OFFSET

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                ) {
                    val trackHeight = 10.dp.toPx()
                    val trackTop = (size.height - trackHeight) / 2f
                    val trackLeft = halfHandlePx
                    val bedX = trackLeft + (bedOffset.toFloat() / NightFriezeScale.MAX_OFFSET) * trackWidthPx
                    val wakeX = trackLeft + (wakeOffset.toFloat() / NightFriezeScale.MAX_OFFSET) * trackWidthPx
                    val midnightX = trackLeft + midnightFraction * trackWidthPx

                    drawRoundRect(
                        color = colors.surfaceVariant,
                        topLeft = Offset(trackLeft, trackTop),
                        size = Size(trackWidthPx, trackHeight),
                        cornerRadius = CornerRadius(trackHeight / 2f, trackHeight / 2f),
                    )
                    drawRoundRect(
                        color = colors.primary,
                        topLeft = Offset(bedX, trackTop),
                        size = Size((wakeX - bedX).coerceAtLeast(0f), trackHeight),
                        cornerRadius = CornerRadius(trackHeight / 2f, trackHeight / 2f),
                    )
                    drawLine(
                        color = colors.outline,
                        start = Offset(midnightX, trackTop - 6.dp.toPx()),
                        end = Offset(midnightX, trackTop + trackHeight + 6.dp.toPx()),
                        strokeWidth = 2.dp.toPx(),
                    )
                }

                FriezeHandle(
                    offset = bedOffset,
                    trackWidthPx = trackWidthPx,
                    description = bedHandleDescription,
                    timeStateText = bedText,
                    minus15Label = minus15Label,
                    plus15Label = plus15Label,
                    onDrag = { candidate ->
                        val next = NightFriezeScale.clampBedOffset(candidate, wakeOffset)
                        if (next != draggingBedOffset) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        draggingBedOffset = next
                    },
                    onDragCommit = {
                        val committed = draggingBedOffset
                        draggingBedOffset = null
                        if (committed != null) {
                            onBedTimeChange(NightFriezeScale.offsetToTime(committed))
                        }
                    },
                    onDragCancel = {
                        draggingBedOffset = null
                    },
                    onStepOrProgress = { candidate ->
                        val clamped = NightFriezeScale.clampBedOffset(candidate, wakeOffset)
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onBedTimeChange(NightFriezeScale.offsetToTime(clamped))
                    },
                )

                FriezeHandle(
                    offset = wakeOffset,
                    trackWidthPx = trackWidthPx,
                    description = wakeHandleDescription,
                    timeStateText = wakeText,
                    minus15Label = minus15Label,
                    plus15Label = plus15Label,
                    onDrag = { candidate ->
                        val next = NightFriezeScale.clampWakeOffset(candidate, bedOffset)
                        if (next != draggingWakeOffset) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        draggingWakeOffset = next
                    },
                    onDragCommit = {
                        val committed = draggingWakeOffset
                        draggingWakeOffset = null
                        if (committed != null) {
                            onFinalWakeChange(NightFriezeScale.offsetToTime(committed))
                        }
                    },
                    onDragCancel = {
                        draggingWakeOffset = null
                    },
                    onStepOrProgress = { candidate ->
                        val clamped = NightFriezeScale.clampWakeOffset(candidate, bedOffset)
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onFinalWakeChange(NightFriezeScale.offsetToTime(clamped))
                    },
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(texts.time(LocalTime.of(18, 0)), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                Text(texts.time(LocalTime.of(0, 0)), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                Text(texts.time(LocalTime.of(6, 0)), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                Text(texts.time(LocalTime.of(11, 45)), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }

            Text(
                text = stringResource(R.string.diary_frieze_hint),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun FriezeHandle(
    offset: Int,
    trackWidthPx: Float,
    description: String,
    timeStateText: String,
    minus15Label: String,
    plus15Label: String,
    onDrag: (Int) -> Unit,
    onDragCommit: () -> Unit,
    onDragCancel: () -> Unit,
    onStepOrProgress: (Int) -> Unit,
) {
    val currentOffset by rememberUpdatedState(offset)
    val currentTrackWidth by rememberUpdatedState(trackWidthPx)
    val currentOnDrag by rememberUpdatedState(onDrag)
    val currentOnDragCommit by rememberUpdatedState(onDragCommit)
    val currentOnDragCancel by rememberUpdatedState(onDragCancel)
    val currentOnStepOrProgress by rememberUpdatedState(onStepOrProgress)
    val colors = MaterialTheme.colorScheme
    val xPx = ((offset.toFloat() / NightFriezeScale.MAX_OFFSET) * trackWidthPx).roundToInt()

    Box(
        modifier = Modifier
            .offset { IntOffset(xPx, 0) }
            .size(48.dp)
            .pointerInput(Unit) {
                var startOffset = 0f
                var accumPx = 0f
                detectHorizontalDragGestures(
                    onDragStart = {
                        startOffset = currentOffset.toFloat()
                        accumPx = 0f
                    },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        if (currentTrackWidth <= 0f) return@detectHorizontalDragGestures
                        accumPx += dragAmount
                        val deltaMinutes = (accumPx / currentTrackWidth) * NightFriezeScale.MAX_OFFSET
                        currentOnDrag((startOffset + deltaMinutes).roundToInt())
                    },
                    onDragEnd = { currentOnDragCommit() },
                    onDragCancel = { currentOnDragCancel() },
                )
            }
            .semantics {
                contentDescription = description
                stateDescription = timeStateText
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = offset.toFloat(),
                    range = 0f..NightFriezeScale.MAX_OFFSET.toFloat(),
                    steps = (NightFriezeScale.MAX_OFFSET / NightFriezeScale.STEP_MINUTES) - 1,
                )
                setProgress { target ->
                    currentOnStepOrProgress(target.roundToInt())
                    true
                }
                customActions = listOf(
                    CustomAccessibilityAction(minus15Label) {
                        currentOnStepOrProgress(currentOffset - NightFriezeScale.STEP_MINUTES)
                        true
                    },
                    CustomAccessibilityAction(plus15Label) {
                        currentOnStepOrProgress(currentOffset + NightFriezeScale.STEP_MINUTES)
                        true
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Spacer(
            modifier = Modifier
                .size(22.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(colors.primary)
                .border(2.dp, colors.surface, RoundedCornerShape(4.dp)),
        )
    }
}
