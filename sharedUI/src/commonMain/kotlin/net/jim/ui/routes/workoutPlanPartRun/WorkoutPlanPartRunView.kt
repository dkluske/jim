package net.jim.ui.routes.workoutPlanPartRun

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import cafe.adriel.lyricist.LocalStrings
import kotlinx.coroutines.delay
import net.jim.data.models.WorkoutEntryExercise
import net.jim.data.models.WorkoutPlanExercise
import net.jim.theme.current
import net.jim.ui.WorkoutSummaryRoute
import net.jim.ui.components.WorkoutCard
import net.jim.ui.components.WorkoutPage
import net.jim.ui.components.WorkoutSection
import net.jim.ui.components.WorkoutTag
import kotlin.time.Clock

private data class WorkoutSetInput(val weight: String, val repetitions: String)
private data class EditingSetInput(val key: String, val isWeight: Boolean)

private fun formatWeightForDisplay(weight: String): String {
    if (weight.isBlank() || ('.' !in weight && ',' !in weight)) return weight
    return weight.trimEnd('0').trimEnd('.', ',').ifEmpty { "0" }
}

@Composable
private fun SetInputCell(
    value: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = MaterialTheme.shapes.extraSmall
    Box(
        modifier = modifier.padding(end = MaterialTheme.current.spacing.compact)
            .then(
                if (active) Modifier
                    .background(MaterialTheme.colorScheme.background, shape)
                    .border(
                        MaterialTheme.current.sizes.borderWidth,
                        MaterialTheme.current.extendedColors.activeFieldOutline,
                        shape
                    )
                    .clip(shape)
                    .clickable(onClick = onClick)
                else Modifier
            )
            .height(MaterialTheme.current.sizes.exerciseCellHeight),
        contentAlignment = Alignment.Center
    ) {
        Text(
            value.ifBlank { "?" },
            color = if (value.isBlank()) MaterialTheme.current.extendedColors.inactiveValue else MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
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
    val previousHistories = remember(part.id, entry.id) {
        exercises.associate { exercise ->
            exercise.id to viewModel.getPreviousExerciseHistory(exercise.jsonExerciseId, entry.id)
        }
    }
    val setInputs = remember(part.id) {
        mutableStateMapOf<String, WorkoutSetInput>().apply {
            exercises.forEach { exercise ->
                val repetitions = (exercise.repetitionInterval as? WorkoutPlanExercise.Repeating)?.repetitions.orEmpty()
                val previousSets = (previousHistories[exercise.id]?.execution
                        as? WorkoutEntryExercise.WeighedRepetitionExerciseExecution)?.sets.orEmpty()
                repeat(repetitions.size.coerceAtLeast(1)) { index ->
                    val repetition = repetitions.getOrNull(index)
                    val previousSet = previousSets.getOrNull(index)
                    put(
                        "${exercise.id}:$index",
                        WorkoutSetInput(
                            previousSet?.weightKg?.toString() ?: repetition?.weight?.toString().orEmpty(),
                            previousSet?.repetitions?.toString() ?: repetition?.repetitions?.toString() ?: "10"
                        )
                    )
                }
            }
        }
    }
    var editingInput by remember(part.id) { mutableStateOf<EditingSetInput?>(null) }
    val current = exercises.getOrNull(exerciseIndex)
    val definition = current?.let { remember(it.jsonExerciseId) { viewModel.getExercise(it.jsonExerciseId) } }
    val previousHistory = current?.let { previousHistories[it.id] }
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
            Surface(color = MaterialTheme.colorScheme.background) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(
                        horizontal = MaterialTheme.current.spacing.screenHorizontal,
                        vertical = MaterialTheme.current.spacing.compact
                    )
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
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            } else {
                                Spacer(Modifier.size(MaterialTheme.current.sizes.stepperButton))
                            }
                            Surface(
                                shape = MaterialTheme.current.extraShapes.innerTile,
                                color = if (restSeconds > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest
                            ) {
                                Text(
                                    "${(restSeconds / 60).toString().padStart(2, '0')}:${
                                        (restSeconds % 60).toString().padStart(2, '0')
                                    }",
                                    modifier = Modifier.padding(
                                        horizontal = MaterialTheme.current.spacing.lg,
                                        vertical = MaterialTheme.current.spacing.sm
                                    ),
                                    color = if (restSeconds > 0) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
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
                                    tint = if (exerciseIndex < exercises.lastIndex) MaterialTheme.colorScheme.primary else MaterialTheme.current.extendedColors.inactiveValue
                                )
                            }
                        }
                    }
                }
            }
        },
        verticalSpacing = MaterialTheme.current.spacing.sm,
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
            viewModel.root.navStack.value += WorkoutSummaryRoute(entry.id)
        },
        onBack = { viewModel.root.navStack.value.remove(viewModel.routeOrigin) }
    ) {
        if (exercises.isEmpty()) {
            WorkoutCard { Text(strings.noExercisesInWorkout, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        } else {
            LinearProgressIndicator(
                progress = { if (totalSets == 0) 0f else completedSets.toFloat() / totalSets },
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
            )
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.current.spacing.sm)
            ) {
                exercises.forEachIndexed { index, exercise ->
                    val exerciseName =
                        remember(exercise.jsonExerciseId) { viewModel.getExercise(exercise.jsonExerciseId).name }
                    FilterChip(
                        selected = index == exerciseIndex,
                        onClick = { exerciseIndex = index },
                        label = { Text("${index + 1}  $exerciseName", maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.background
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
                }
                WorkoutTag(
                    strings.exerciseNumber.replace("%1\$d", (exerciseIndex + 1).toString())
                        .replace("%2\$d", exercises.size.toString()),
                    true
                )
            }
            WorkoutSection(strings.allSets)
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = MaterialTheme.current.spacing.cardGap),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "#",
                    modifier = Modifier.weight(.42f),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall
                )
                Box(
                    Modifier.weight(1f).padding(end = MaterialTheme.current.spacing.compact),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "KG",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
                Box(
                    Modifier.weight(1f).padding(end = MaterialTheme.current.spacing.compact),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (strings.repetitions.startsWith("Wieder")) "WDH" else "REPS",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
                Box(Modifier.weight(1.05f), contentAlignment = Alignment.Center) {
                    Text(
                        if (strings.repetitions.startsWith("Wieder")) "ZULETZT" else "LAST",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
                Spacer(Modifier.width(MaterialTheme.current.sizes.exerciseSetControl))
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
                val rowShape = MaterialTheme.shapes.small
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .background(
                            if (activeSet) MaterialTheme.current.extendedColors.activeSetContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                            rowShape
                        )
                        .border(
                            if (activeSet) MaterialTheme.current.sizes.activeBorderWidth else MaterialTheme.current.sizes.borderWidth,
                            if (activeSet) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest,
                            rowShape
                        )
                        .clickable { selectedSetByExercise[exercise.id] = index }
                        .padding(
                            horizontal = MaterialTheme.current.spacing.cardGap,
                            vertical = MaterialTheme.current.spacing.rowInset
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(.42f), contentAlignment = Alignment.CenterStart) {
                        Text(
                            "${index + 1}",
                            modifier = Modifier
                                .background(
                                    if (activeSet) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    RoundedCornerShape(50)
                                )
                                .padding(
                                    horizontal = if (activeSet) MaterialTheme.current.spacing.sm else MaterialTheme.current.spacing.tight,
                                    vertical = MaterialTheme.current.spacing.xs
                                ),
                            color = if (activeSet) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    SetInputCell(
                        value = formatWeightForDisplay(input.weight),
                        active = activeSet,
                        modifier = Modifier.weight(1f),
                        onClick = { editingInput = EditingSetInput(inputKey, isWeight = true) }
                    )
                    SetInputCell(
                        value = input.repetitions,
                        active = activeSet,
                        modifier = Modifier.weight(1f),
                        onClick = { editingInput = EditingSetInput(inputKey, isWeight = false) }
                    )
                    Text(
                        previousText,
                        modifier = Modifier.weight(1.05f),
                        color = if (activeSet) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelSmall,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        maxLines = 1
                    )
                    Box(
                        modifier = Modifier.size(MaterialTheme.current.sizes.exerciseSetControl)
                            .background(
                                if (done) MaterialTheme.colorScheme.primary else if (activeSet) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                                MaterialTheme.current.extraShapes.segmentedControl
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
                            color = if (done || activeSet) MaterialTheme.colorScheme.background else MaterialTheme.current.extendedColors.inactiveValue,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            editingInput?.let { target ->
                val editedSet = setInputs[target.key] ?: WorkoutSetInput("", "")
                SetInputDialog(
                    title = if (target.isWeight) strings.weightKg else strings.repetitions,
                    value = if (target.isWeight) editedSet.weight else editedSet.repetitions,
                    isWeight = target.isWeight,
                    onValueChange = { value ->
                        setInputs[target.key] = if (target.isWeight) editedSet.copy(weight = value)
                        else editedSet.copy(repetitions = value)
                    },
                    onDismiss = { editingInput = null }
                )
            }
        }
        Spacer(Modifier.height(MaterialTheme.current.spacing.md))
    }
}
