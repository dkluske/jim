package net.jim.ui.routes.workout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import cafe.adriel.lyricist.LocalStrings
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import net.jim.data.models.WorkoutEntryExercise
import net.jim.theme.current
import net.jim.ui.components.SecondaryRouteScaffold
import net.jim.ui.components.WorkoutCard

@Composable
fun WorkoutSummaryView(viewModel: WorkoutSummaryViewModel) {
    val strings = LocalStrings.current
    val entry = remember { viewModel.entry }
    val part = remember { viewModel.part }
    val exercises = remember { viewModel.exercises() }
    val durationSeconds = ((entry.finishTime ?: entry.startTime) - entry.startTime).inWholeSeconds.coerceAtLeast(0)
    val durationMinutes = (durationSeconds + 59) / 60
    val totalSets = exercises.sumOf {
        (it.execution as? WorkoutEntryExercise.WeighedRepetitionExerciseExecution)?.sets?.size ?: 0
    }
    val totalVolume = exercises.sumOf { summaryExercise ->
        (summaryExercise.execution as? WorkoutEntryExercise.WeighedRepetitionExerciseExecution)
            ?.sets.orEmpty().sumOf { set -> (set.weightKg ?: 0.0) * set.repetitions }
    }
    val date = (entry.finishTime ?: entry.startTime).toLocalDateTime(TimeZone.currentSystemDefault()).date
    val dateText =
        "${date.day.toString().padStart(2, '0')}.${date.monthNumber.toString().padStart(2, '0')}.${date.year}"

    SecondaryRouteScaffold(
        viewModel = viewModel,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.current.spacing.xxs)) {
                Text(part.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Text(
                    dateText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        onBack = viewModel::goBack
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = MaterialTheme.current.spacing.screenHorizontal),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.current.spacing.md)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.current.spacing.sm)
            ) {
                SummaryStatCard(
                    value = durationMinutes.toString(),
                    unit = strings.minutesShort,
                    label = strings.duration,
                    modifier = Modifier.weight(1f)
                )
                SummaryStatCard(
                    value = formatNumber(totalVolume),
                    unit = strings.kgShort,
                    label = strings.volume,
                    modifier = Modifier.weight(1f)
                )
                SummaryStatCard(
                    value = totalSets.toString(),
                    unit = "",
                    label = strings.setsLabel,
                    modifier = Modifier.weight(1f)
                )
            }

            SummarySectionHeading(strings.exercises)
            exercises.forEachIndexed { index, exercise ->
                ExerciseSummaryCard(index + 1, exercise, strings)
            }
        }
    }
}

@Composable
private fun SummarySectionHeading(text: String) {
    Text(
        text.uppercase(),
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun SummaryStatCard(value: String, unit: String, label: String, modifier: Modifier = Modifier) {
    WorkoutCard(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.current.spacing.xs)) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.current.spacing.xs)
            ) {
                Text(
                    value,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1
                )
                if (unit.isNotEmpty()) {
                    Text(
                        unit,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ExerciseSummaryCard(index: Int, exercise: WorkoutSummaryExercise, strings: net.jim.i18n.Strings) {
    val execution = exercise.execution as? WorkoutEntryExercise.WeighedRepetitionExerciseExecution
    val previousSets =
        (exercise.previousExecution as? WorkoutEntryExercise.WeighedRepetitionExerciseExecution)?.sets.orEmpty()
    val sets = execution?.sets.orEmpty()
    val volume = sets.sumOf { (it.weightKg ?: 0.0) * it.repetitions }

    WorkoutCard {
        Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.current.spacing.sm)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.current.spacing.md)
            ) {
                Box(
                    modifier = Modifier
                        .size(MaterialTheme.current.sizes.indexBadge)
                        .background(
                            MaterialTheme.colorScheme.surfaceContainerHighest,
                            MaterialTheme.current.extraShapes.circle
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text("$index", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(exercise.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        "${sets.size} ${strings.setsLabel.lowercase()} · ${formatNumber(volume)} ${strings.kgShort} ${strings.volume.lowercase()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (sets.isEmpty()) {
                Text(strings.noSetsRecorded, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    SummaryTableHeader("#", Modifier.weight(.42f), TextAlign.Start)
                    SummaryTableHeader(strings.kgShort.uppercase(), Modifier.weight(1f), TextAlign.Center)
                    SummaryTableHeader(strings.repsLabel.uppercase(), Modifier.weight(1f), TextAlign.Center)
                    SummaryTableHeader(strings.lastSession.uppercase(), Modifier.weight(1.25f), TextAlign.Center)
                }
                sets.forEachIndexed { setIndex, set ->
                    val previous = previousSets.getOrNull(setIndex)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = MaterialTheme.current.spacing.xs),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            (setIndex + 1).toString(), Modifier.weight(.42f),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            set.weightKg?.let(::formatNumber) ?: "—", Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            set.repetitions.toString(), Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            previous?.let { previousSet ->
                                "${previousSet.weightKg?.let(::formatNumber) ?: "—"} × ${previousSet.repetitions}"
                            } ?: "—",
                            Modifier.weight(1.25f),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryTableHeader(text: String, modifier: Modifier, textAlign: TextAlign) {
    Text(
        text,
        modifier = modifier,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.labelSmall,
        textAlign = textAlign,
        maxLines = 1
    )
}

private fun formatNumber(value: Double): String {
    val rounded = (value * 10).toLong() / 10.0
    return if (rounded % 1.0 == 0.0) rounded.toLong().toString() else rounded.toString()
}
