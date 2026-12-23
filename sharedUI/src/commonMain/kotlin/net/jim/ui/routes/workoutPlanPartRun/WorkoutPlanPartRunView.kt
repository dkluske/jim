package net.jim.ui.routes.workoutPlanPartRun

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cafe.adriel.lyricist.LocalStrings
import kotlinx.coroutines.delay
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import net.jim.data.models.WorkoutEntryExercise
import net.jim.data.models.WorkoutPlanExercise
import net.jim.ui.components.WorkoutCard
import net.jim.ui.components.WorkoutPage
import net.jim.ui.components.WorkoutSection
import net.jim.ui.components.WorkoutTag
import kotlin.time.Clock

private data class WorkoutSetInput(val weight: String, val repetitions: String)

@Composable
fun WorkoutPlanPartRunView(viewModel: WorkoutPlanPartRunViewModel) {
    val strings = LocalStrings.current
    val part = remember { viewModel.getPart() }
    val exercises = part.exercises.sortedBy { it.index }
    val entry = remember(part.id) { viewModel.startWorkout(part) }
    var now by remember { mutableStateOf(Clock.System.now()) }
    LaunchedEffect(entry.id) {
        while (true) {
            delay(1000)
            now = Clock.System.now()
        }
    }
    var exerciseIndex by remember { mutableIntStateOf(0) }
    var restSeconds by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            if (restSeconds > 0) restSeconds -= 1
        }
    }
    val completedByExercise = remember(part.id) { mutableStateMapOf<kotlin.uuid.Uuid, Int>() }
    val selectedSetByExercise = remember(part.id) { mutableStateMapOf<kotlin.uuid.Uuid, Int>() }
    val setInputs = remember(part.id) {
        mutableStateMapOf<String, WorkoutSetInput>().apply {
            exercises.forEach { exercise ->
                val repetitions = (exercise.repetitionInterval as? WorkoutPlanExercise.Repeating)?.repetitions.orEmpty()
                repetitions.forEachIndexed { index, repetition ->
                    put(
                        "${exercise.id}:$index",
                        WorkoutSetInput(repetition.weight?.toString() ?: "", repetition.repetitions.toString())
                    )
                }
                if (repetitions.isEmpty()) put("${exercise.id}:0", WorkoutSetInput("", "10"))
            }
        }
    }
    val current = exercises.getOrNull(exerciseIndex)
    val definition = current?.let { remember(it.jsonExerciseId) { viewModel.getExercise(it.jsonExerciseId) } }
    val previousHistory = current?.let { exercise ->
        remember(exercise.jsonExerciseId, entry.id) {
            viewModel.getPreviousExerciseHistory(exercise.jsonExerciseId, entry.id)
        }
    }
    val setCount = (current?.repetitionInterval as? WorkoutPlanExercise.Repeating)?.repetitions?.size ?: 1
    val totalSets =
        exercises.sumOf { (it.repetitionInterval as? WorkoutPlanExercise.Repeating)?.repetitions?.size ?: 1 }
    val completedSets = exercises.sumOf { exercise ->
        (completedByExercise[exercise.id]
            ?: 0).coerceAtMost((exercise.repetitionInterval as? WorkoutPlanExercise.Repeating)?.repetitions?.size ?: 1)
    }
    val elapsedSeconds = ((now - entry.startTime).inWholeSeconds).coerceAtLeast(0)
    val elapsedText =
        "${(elapsedSeconds / 60).toString().padStart(2, '0')}:${(elapsedSeconds % 60).toString().padStart(2, '0')}"
    WorkoutPage(
        title = part.name,
        subtitle = strings.workoutElapsedSummary.replace("%1\$s", elapsedText)
            .replace("%2\$d", completedSets.toString()).replace("%3\$d", totalSets.toString()),
        action = strings.stop,
        bottomBar = {
            Surface(color = Color(0xFF0B0B0C)) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp)
                ) {
                    if (exercises.isNotEmpty()) {
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            if (exerciseIndex > 0) {
                                IconButton(onClick = { exerciseIndex -= 1 }) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = strings.previous,
                                        tint = Color(0xFFC6F432)
                                    )
                                }
                            } else {
                                Spacer(Modifier.size(48.dp))
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (restSeconds > 0) MaterialTheme.colorScheme.primary else Color(0xFF26262A)
                            ) {
                                Text(
                                    "${(restSeconds / 60).toString().padStart(2, '0')}:${
                                        (restSeconds % 60).toString().padStart(2, '0')
                                    }",
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                    color = if (restSeconds > 0) MaterialTheme.colorScheme.onPrimary else Color(
                                        0xFFA1A1AA
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            IconButton(
                                enabled = exerciseIndex < exercises.lastIndex,
                                onClick = { exerciseIndex += 1 }
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = strings.nextExercise,
                                    tint = if (exerciseIndex < exercises.lastIndex) Color(0xFFC6F432) else Color(
                                        0xFF55555A
                                    )
                                )
                            }
                        }
                    }
                }
            }
        },
        verticalSpacing = 8.dp,
        onAction = {
            val executions = exercises.associate { exercise ->
                val completed = completedByExercise[exercise.id] ?: 0
                val sets = (0 until completed).mapNotNull { index ->
                    setInputs["${exercise.id}:$index"]?.let { input ->
                        input.repetitions.toIntOrNull()?.let { repetitions ->
                            WorkoutEntryExercise.WeighedRepetitionExerciseExecution.Set(
                                repetitions = repetitions,
                                weightKg = input.weight.replace(',', '.').toDoubleOrNull()
                            )
                        }
                    }
                }
                exercise.id to WorkoutEntryExercise.WeighedRepetitionExerciseExecution(sets, intensity = 0)
            }
            viewModel.finishWorkout(entry, executions)
            viewModel.root.navStack.value.remove(viewModel.routeOrigin)
        },
        onBack = { viewModel.root.navStack.value.remove(viewModel.routeOrigin) }
    ) {
        if (exercises.isEmpty()) {
            WorkoutCard { Text(strings.noExercisesInWorkout, color = Color(0xFFA1A1AA)) }
        } else {
            LinearProgressIndicator(
                progress = { if (totalSets == 0) 0f else completedSets.toFloat() / totalSets },
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFFC6F432),
                trackColor = Color(0xFF26262A)
            )
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                exercises.forEachIndexed { index, exercise ->
                    val exerciseName =
                        remember(exercise.jsonExerciseId) { viewModel.getExercise(exercise.jsonExerciseId).name }
                    FilterChip(
                        selected = index == exerciseIndex,
                        onClick = { exerciseIndex = index },
                        label = { Text("${index + 1}  $exerciseName", maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFC6F432),
                            selectedLabelColor = Color(0xFF0B0B0C)
                        )
                    )
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        definition?.name.orEmpty(),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(definition?.category?.name.orEmpty(), color = Color(0xFFA1A1AA))
                }
                WorkoutTag(
                    strings.exerciseNumber.replace("%1\$d", (exerciseIndex + 1).toString())
                        .replace("%2\$d", exercises.size.toString()),
                    true
                )
            }
            WorkoutSection(strings.allSets)
            repeat(setCount) { index ->
                val exercise = current ?: return@repeat
                val inputKey = "${exercise.id}:$index"
                val input = setInputs.getValue(inputKey)
                val nextSetIndex = completedByExercise[exercise.id] ?: 0
                val activeSet = index == (selectedSetByExercise[exercise.id] ?: completedByExercise[exercise.id] ?: 0)
                val canComplete = index == nextSetIndex
                WorkoutCard(modifier = Modifier.clickable { selectedSetByExercise[exercise.id] = index }) {
                    if (activeSet) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedTextField(
                                value = input.weight,
                                onValueChange = {
                                    val updated = input.copy(weight = it)
                                    setInputs[inputKey] = updated
                                },
                                modifier = Modifier.weight(1f),
                                label = { Text(strings.weightKg) },
                                shape = RoundedCornerShape(14.dp),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = input.repetitions,
                                onValueChange = {
                                    val updated = input.copy(repetitions = it)
                                    setInputs[inputKey] = updated
                                },
                                modifier = Modifier.weight(1f),
                                label = { Text(strings.repetitions) },
                                shape = RoundedCornerShape(14.dp),
                                singleLine = true
                            )
                        }
                    } else {
                        Text(
                            "${input.weight.ifBlank { "-" }} kg x ${input.repetitions.ifBlank { "-" }}",
                            color = Color(0xFFA1A1AA),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    if (activeSet && canComplete) {
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = {
                                val done = index + 1
                                completedByExercise[exercise.id] = done
                                if (done < setCount) selectedSetByExercise[exercise.id] = done
                                restSeconds = 90
                                if (done == setCount && exerciseIndex < exercises.lastIndex) exerciseIndex += 1
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFC6F432),
                                contentColor = Color(0xFF0B0B0C)
                            )
                        ) { Text(strings.completeSet, fontWeight = FontWeight.Bold) }
                    }
                }
            }
            previousHistory?.let { history ->
                val finishDate = history.finishTime.toLocalDateTime(TimeZone.currentSystemDefault())
                val dateLabel = "${finishDate.day.toString().padStart(2, '0')}.${
                    finishDate.monthNumber.toString().padStart(2, '0')
                }.${finishDate.year}"
                val sets =
                    (history.execution as? WorkoutEntryExercise.WeighedRepetitionExerciseExecution)?.sets.orEmpty()
                if (sets.isNotEmpty()) {
                    WorkoutCard {
                        WorkoutSection(strings.lastSession, dateLabel)
                        Spacer(Modifier.height(10.dp))
                        sets.forEach { set ->
                            Text(
                                set.weightKg?.let { "$it kg x ${set.repetitions}" }
                                    ?: "${set.repetitions} ${strings.repetitions}",
                                color = Color(0xFFA1A1AA),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}
