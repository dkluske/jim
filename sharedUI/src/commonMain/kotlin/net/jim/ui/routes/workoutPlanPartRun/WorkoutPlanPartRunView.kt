package net.jim.ui.routes.workoutPlanPartRun

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cafe.adriel.lyricist.LocalStrings
import kotlinx.coroutines.delay
import net.jim.data.models.WorkoutPlanExercise
import net.jim.ui.components.WorkoutCard
import net.jim.ui.components.WorkoutPage
import net.jim.ui.components.WorkoutSection
import net.jim.ui.components.WorkoutTag
import kotlin.time.Clock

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
    val completedByExercise = remember(part.id) { mutableStateMapOf<kotlin.uuid.Uuid, Int>() }
    val current = exercises.getOrNull(exerciseIndex)
    val definition = current?.let { remember(it.jsonExerciseId) { viewModel.getExercise(it.jsonExerciseId) } }
    val setCount = (current?.repetitionInterval as? WorkoutPlanExercise.Repeating)?.repetitions?.size ?: 1
    val set = ((current?.let { completedByExercise[it.id] } ?: 0) + 1).coerceAtMost(setCount)
    val totalSets =
        exercises.sumOf { (it.repetitionInterval as? WorkoutPlanExercise.Repeating)?.repetitions?.size ?: 1 }
    val completedSets = exercises.sumOf { exercise ->
        (completedByExercise[exercise.id]
            ?: 0).coerceAtMost((exercise.repetitionInterval as? WorkoutPlanExercise.Repeating)?.repetitions?.size ?: 1)
    }
    val elapsedSeconds = ((now - entry.startTime).inWholeSeconds).coerceAtLeast(0)
    val elapsedText =
        "${(elapsedSeconds / 60).toString().padStart(2, '0')}:${(elapsedSeconds % 60).toString().padStart(2, '0')}"
    val firstRepetition = (current?.repetitionInterval as? WorkoutPlanExercise.Repeating)?.repetitions?.firstOrNull()
    var weight by remember(current?.id) { mutableStateOf(firstRepetition?.weight?.toString() ?: "") }
    var reps by remember(current?.id) { mutableStateOf(firstRepetition?.repetitions?.toString() ?: "") }

    WorkoutPage(
        title = part.name,
        subtitle = strings.workoutElapsedSummary.replace("%1\$s", elapsedText)
            .replace("%2\$d", completedSets.toString()).replace("%3\$d", totalSets.toString()),
        action = strings.stop,
        onAction = {
            viewModel.finishWorkout(entry)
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
                    WorkoutTag(
                        text = "${index + 1}  $exerciseName",
                        active = index == exerciseIndex
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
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
            WorkoutCard {
                WorkoutSection(
                    strings.setsDone.replace("%1\$d", set.toString()).replace("%2\$d", setCount.toString()),
                    if (firstRepetition?.weight != null) strings.previousPerformance.replace(
                        "%1\$s",
                        firstRepetition.weight.toString()
                    ).replace("%2\$s", firstRepetition.repetitions.toString()) else null
                )
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        weight,
                        { weight = it },
                        modifier = Modifier.weight(1f),
                        label = { Text(strings.weightKg) },
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true
                    )
                    OutlinedTextField(
                        reps,
                        { reps = it },
                        modifier = Modifier.weight(1f),
                        label = { Text(strings.repetitions) },
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true
                    )
                }
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = {
                        current?.let { exercise ->
                            val done = ((completedByExercise[exercise.id] ?: 0) + 1).coerceAtMost(setCount)
                            completedByExercise[exercise.id] = done
                            if (done == setCount && exerciseIndex < exercises.lastIndex) exerciseIndex += 1
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFC6F432),
                        contentColor = Color(0xFF0B0B0C)
                    )
                ) { Text(strings.completeSet, fontWeight = FontWeight.Bold) }
                Spacer(Modifier.height(10.dp)); Text(
                strings.rest,
                modifier = Modifier.align(Alignment.CenterHorizontally),
                color = Color(0xFFA1A1AA)
            )
            }
            WorkoutSection(strings.allSets)
            repeat(setCount) { index ->
                WorkoutCard {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(strings.setCount.replace("%d", (index + 1).toString()))
                        Text("${weight.ifBlank { "—" }} kg × ${reps.ifBlank { "—" }}", color = Color(0xFFA1A1AA))
                        WorkoutTag(if (index + 1 < set) strings.finished else strings.pending, index + 1 < set)
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = {
                    exerciseIndex = (exerciseIndex - 1).coerceAtLeast(0)
                }) { Text(strings.previous) }
                Button(onClick = {
                    exerciseIndex = (exerciseIndex + 1).coerceAtMost(exercises.lastIndex)
                }) { Text(strings.nextExercise) }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}
