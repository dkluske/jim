package net.jim.ui.routes.workoutPlanPartRun

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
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
import net.jim.data.models.WorkoutEntryExercise
import net.jim.data.models.WorkoutPlanExercise
import net.jim.ui.components.WorkoutCard
import net.jim.ui.components.WorkoutPage
import net.jim.ui.components.WorkoutSection
import net.jim.ui.components.WorkoutTag
import kotlin.time.Clock

private data class WorkoutSetInput(val weight: String, val repetitions: String)

@Composable
private fun SetInputCell(
    value: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    onValueChange: (String) -> Unit
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier.padding(end = 6.dp)
            .then(
                if (active) Modifier.background(Color(0xFF0B0B0C), shape)
                    .border(1.dp, Color(0xFF38383D), shape)
                else Modifier
            )
            .height(42.dp),
        contentAlignment = Alignment.Center
    ) {
        if (active) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                singleLine = true,
                textStyle = MaterialTheme.typography.titleMedium.copy(
                    color = Color(0xFFF4F4F5),
                    fontWeight = FontWeight.SemiBold,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                ),
                decorationBox = { innerTextField ->
                    Box(contentAlignment = Alignment.Center) {
                        if (value.isEmpty()) Text("—", color = Color(0xFF55555A))
                        innerTextField()
                    }
                }
            )
        } else {
            Text(
                value.ifBlank { "—" },
                color = Color(0xFFF4F4F5),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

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
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "#",
                    modifier = Modifier.weight(.42f),
                    color = Color(0xFFA1A1AA),
                    style = MaterialTheme.typography.labelSmall
                )
                Box(Modifier.weight(1f).padding(end = 6.dp), contentAlignment = Alignment.Center) {
                    Text("KG", color = Color(0xFFA1A1AA), style = MaterialTheme.typography.labelSmall)
                }
                Box(Modifier.weight(1f).padding(end = 6.dp), contentAlignment = Alignment.Center) {
                    Text(
                        if (strings.repetitions.startsWith("Wieder")) "WDH" else "REPS",
                        color = Color(0xFFA1A1AA),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
                Box(Modifier.weight(1.05f), contentAlignment = Alignment.Center) {
                    Text(
                        if (strings.repetitions.startsWith("Wieder")) "ZULETZT" else "LAST",
                        color = Color(0xFFA1A1AA),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
                Spacer(Modifier.width(38.dp))
            }
            repeat(setCount) { index ->
                val exercise = current ?: return@repeat
                val inputKey = "${exercise.id}:$index"
                val input = setInputs.getValue(inputKey)
                val nextSetIndex = completedByExercise[exercise.id] ?: 0
                val activeSet = index == (selectedSetByExercise[exercise.id] ?: completedByExercise[exercise.id] ?: 0)
                val canComplete = index == nextSetIndex
                val done = index < nextSetIndex
                val previousSets =
                    (previousHistory?.execution as? WorkoutEntryExercise.WeighedRepetitionExerciseExecution)?.sets.orEmpty()
                val previousSet = previousSets.getOrNull(index)
                val previousText = previousSet?.let { set ->
                    "${
                        set.weightKg?.let {
                            if (it % 1.0 == 0.0) it.toInt().toString() else it.toString()
                        } ?: "—"
                    }×${set.repetitions}"
                } ?: "—"
                val rowShape = RoundedCornerShape(16.dp)
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .background(if (activeSet) Color(0xFF151709) else Color(0xFF161618), rowShape)
                        .border(
                            if (activeSet) 1.5.dp else 1.dp,
                            if (activeSet) Color(0xFFC6F432) else Color(0xFF26262A),
                            rowShape
                        )
                        .clickable { selectedSetByExercise[exercise.id] = index }
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(.42f), contentAlignment = Alignment.CenterStart) {
                        Text(
                            "${index + 1}",
                            modifier = Modifier
                                .background(
                                    if (activeSet) Color(0xFFC6F432) else Color.Transparent,
                                    RoundedCornerShape(50)
                                )
                                .padding(horizontal = if (activeSet) 8.dp else 5.dp, vertical = 4.dp),
                            color = if (activeSet) Color(0xFF0B0B0C) else Color(0xFFF4F4F5),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    SetInputCell(
                        value = input.weight,
                        active = activeSet,
                        modifier = Modifier.weight(1f),
                        onValueChange = { setInputs[inputKey] = input.copy(weight = it) }
                    )
                    SetInputCell(
                        value = input.repetitions,
                        active = activeSet,
                        modifier = Modifier.weight(1f),
                        onValueChange = { setInputs[inputKey] = input.copy(repetitions = it) }
                    )
                    Text(
                        previousText,
                        modifier = Modifier.weight(1.05f),
                        color = if (activeSet) Color(0xFFC6F432) else Color(0xFFA1A1AA),
                        style = MaterialTheme.typography.labelSmall,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        maxLines = 1
                    )
                    Box(
                        modifier = Modifier.size(38.dp)
                            .background(
                                if (done) Color(0xFFC6F432) else if (activeSet) Color(0xFFC6F432) else Color(
                                    0xFF1F1F22
                                ), RoundedCornerShape(13.dp)
                            )
                            .clickable(enabled = canComplete) {
                                val completed = index + 1
                                completedByExercise[exercise.id] = completed
                                if (completed < setCount) selectedSetByExercise[exercise.id] = completed
                                restSeconds = 90
                                if (completed == setCount && exerciseIndex < exercises.lastIndex) exerciseIndex += 1
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "✓",
                            color = if (done || activeSet) Color(0xFF0B0B0C) else Color(0xFF55555A),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}
